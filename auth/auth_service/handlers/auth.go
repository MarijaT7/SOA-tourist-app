package handlers

import (
	"bytes"
	"database/sql"
	"encoding/json"
	"io"
	"log"
	"net/http"
	"time"
	"auth-service/database"
	"auth-service/models"
	"auth-service/saga"
	"auth-service/utils"
	"github.com/gin-gonic/gin"
	"github.com/golang-jwt/jwt/v5"
)

type AuthHandler struct {
	db              *database.Database
	jwtSecret       []byte
	tokenExpiration time.Duration
	rabbitMQ        *saga.RabbitMQ
}

func NewAuthHandler(db *database.Database, jwtSecret []byte, rabbitMQ *saga.RabbitMQ) *AuthHandler {
	return &AuthHandler{
		db:              db,
		jwtSecret:       jwtSecret,
		tokenExpiration: 24 * time.Hour,
		rabbitMQ:        rabbitMQ,
	}
}

func (h *AuthHandler) Register(c *gin.Context) {
	var user models.UserRegister

	if err := c.ShouldBindJSON(&user); err != nil {
		c.JSON(http.StatusBadRequest, gin.H{
			"error":   "Invalid input format",
			"details": err.Error(),
		})
		return
	}

	if err := user.Validate(); err != nil {
		c.JSON(http.StatusBadRequest, gin.H{"error": err.Error()})
		return
	}

	var exists bool
	err := h.db.DB.QueryRow("SELECT EXISTS(SELECT 1 FROM users WHERE username = $1)", user.Username).Scan(&exists)
	if err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": "Database error, username already in use"})
		return
	}

	err = h.db.DB.QueryRow("SELECT EXISTS(SELECT 1 FROM users WHERE email = $1)", user.Email).Scan(&exists)
	if err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": "Database error, email already in use"})
		return
	}

	hashedPassword, err := utils.HashPassword(user.Password)
	if err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": "Password hashing error"})
		return
	}

	tx, err := h.db.DB.Begin()
	if err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": "Transaction failed to start"})
		return
	}

	_, err = tx.Exec(`INSERT INTO users (username, password, email, role) VALUES ($1, $2, $3, $4)`,
		user.Username, hashedPassword, user.Email, user.Role)
	if err != nil {
		tx.Rollback()
		c.JSON(http.StatusInternalServerError, gin.H{"error": "Transaction failed to create user"})
		return
	}

	stakeholderPayload := map[string]interface{}{
		"firstname": user.Firstname,
		"lastname":  user.Lastname,
		"username":  user.Username,
		"email":     user.Email,
		"password":  hashedPassword,
		"role":      user.Role,
		"isBlocked": false,
	}

	body, _ := json.Marshal(stakeholderPayload)
	resp, err := http.Post(
		"http://stakeholder-service:8081/api/users/internal/create",
		"application/json",
		bytes.NewBuffer(body),
	)

	if err != nil || resp.StatusCode != http.StatusCreated {
		tx.Rollback()

		if pubErr := h.rabbitMQ.PublishRollback(user.Username); pubErr != nil {
			log.Printf("SAGA: Failed to publish rollback event for user %s: %v", user.Username, pubErr)
		} else {
			log.Printf("SAGA: Published rollback event for user %s", user.Username)
		}

		c.JSON(http.StatusInternalServerError, gin.H{"error": "Failed to sync with stakeholder service, rolling back"})
		return
	}

	log.Printf("Stakeholder response status: %d", resp.StatusCode)
	bodyBytes, _ := io.ReadAll(resp.Body)
	log.Printf("Stakeholder response body: %s", string(bodyBytes))

	if err = tx.Commit(); err != nil {
		if pubErr := h.rabbitMQ.PublishRollback(user.Username); pubErr != nil {
			log.Printf("SAGA: Failed to publish rollback event for user %s: %v", user.Username, pubErr)
		}
		c.JSON(http.StatusInternalServerError, gin.H{"error": "Transaction failed to commit"})
		return
	}

	c.JSON(http.StatusCreated, gin.H{
		"message": "User registered successfully",
	})
}

func (h *AuthHandler) Login(c *gin.Context) {
	var login models.UserLogin
	if err := c.ShouldBindJSON(&login); err != nil {
		c.JSON(http.StatusBadRequest, gin.H{"error": "Invalid login data"})
		return
	}

	var user models.User
	err := h.db.DB.QueryRow(`SELECT id, username, password, role FROM users WHERE username = $1`,
		login.Username).Scan(&user.ID, &user.Username, &user.Password, &user.Role)

	if err == sql.ErrNoRows {
		c.JSON(http.StatusUnauthorized, gin.H{"error": "Invalid credentials"})
		return
	}

	if err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": "Login failed"})
		return
	}

	if !utils.CheckPassword(login.Password, user.Password) {
		c.JSON(http.StatusUnauthorized, gin.H{"error": "Invalid credentials"})
		return
	}

	now := time.Now()
	claims := jwt.MapClaims{
		"user_id":  user.ID,
		"username": user.Username,
		"role":     user.Role,
		"iss":      "AuthService",
		"iat":      now.Unix(),
		"exp":      now.Add(h.tokenExpiration).Unix(),
	}

	token := jwt.NewWithClaims(jwt.SigningMethodHS256, claims)
	tokenString, err := token.SignedString(h.jwtSecret)
	if err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": "Token generation failed"})
		return
	}

	c.JSON(http.StatusOK, gin.H{
		"token":      tokenString,
		"expires_in": h.tokenExpiration.Seconds(),
		"token_type": "Bearer",
	})
}

func (h *AuthHandler) Logout(c *gin.Context) {
	c.JSON(http.StatusOK, gin.H{
		"message": "successfully logged out",
	})
}
