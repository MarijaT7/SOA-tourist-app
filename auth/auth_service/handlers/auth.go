package handlers

import (
	"net/http"
	"time"
	"database/sql"
	"auth-service/models"
	"auth-service/utils"
	"github.com/gin-gonic/gin"
	"github.com/golang-jwt/jwt/v5"
)

type AuthHandler struct{
	db	*database.Database
	jwtSecret	[]byte
	tokenExpiration	time.Duration
}

func NewAuthHandler(db *database.Database, jwtSecret []byte) *AuthHandler {
	return &AuthHandler{
		db:	db,
		jwtSecret: jwtSecret,
		tokenExpiration: 24 * time.Hour,
	}
}

func (h *AuthHandler) Register(c *gin.Context) {
	var user models.UserRegister

	//Validations
	if err := c.ShouldBindJSON(&user); err != nil {
			c.JSON(http.StatusBadRequest, gin.H{
			"error": "Invalid input format",
			"details": err.Error(),
		})
		return
	}

	if err := user.Validate(); err != nil{
		c.JSON(http.StatusBadRequest, gin.H{"error": err.Error()})
		return
	}

	var exists bool
	err ;= h.db.DB.QueryRow("SELECT EXISTS(SELECT 1 FROM users WHERE username = $1)", user.Username).Scan(&exists)
	if err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": "Database error"})
		return
	}

	hashedPassword, err := utils.HashPassword(user.Password)
	if err != nil{
		c.JSON(http.StatusInternalServerError, gin.H{"error": "Password hashing error"})
		return
	}

	//Transaction
	tx, err := h.db.DB.Begin()
	if err != nil {
		c.JSON(http.StatusInternalServerError, gin.H{"error": "Transaction failed to start"})
		return
	}
	
	err = tx.QueryRow(`INSERT INTO users (username, password) VALUES ($1, $2)`, user.Username, user.Password)
	if err != nil {
		tx.Rollback()
		c.JSON(http.StatusInternalServerError, gin,H{"error": "Transaction failed to create user"})
		return
	}

	if err = tx.Commit(); err != nill{
		c.JSON(http.StatusInternalServerError, gin.H{"error": "Transaction failed to commit"})
		return
	}

	c.JSON(http.StatusCreated, gin.H{
		"message": "User registered successfully",
	})

}

