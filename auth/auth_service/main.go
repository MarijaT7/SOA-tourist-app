package main

import (
	"log"
	"net/http"
	"auth-service/config"
	"auth-service/database"
	"auth-service/handlers"
	"auth-service/jwt"
	"auth-service/saga"
	"github.com/gin-gonic/gin"
)

func main() {
	cfg, err := config.Load()
	if err != nil {
		log.Fatal("Failed to load config:", err)
	}

	db, err := database.NewDatabase(cfg.GetDSN())
	if err != nil {
		log.Fatal("Failed to connect to database:", err)
	}
	defer db.DB.Close()

	rabbitMQ, err := saga.NewRabbitMQ(cfg.RabbitMQURL)
	if err != nil {
		log.Fatal("Failed to connect to RabbitMQ:", err)
	}
	defer rabbitMQ.Close()

	err = rabbitMQ.ConsumeRollbacks(func(username string) {
		log.Printf("SAGA: Rollback triggered for user: %s", username)
		_, err := db.DB.Exec("DELETE FROM users WHERE username = $1", username)
		if err != nil {
			log.Printf("SAGA: Failed to rollback user %s: %v", username, err)
		} else {
			log.Printf("SAGA: Successfully rolled back user %s", username)
		}
	})
	if err != nil {
		log.Fatal("Failed to start rollback consumer:", err)
	}

	if cfg.Enviroment == "production" {
		gin.SetMode(gin.ReleaseMode)
	}

	r := gin.New()
	r.Use(gin.Recovery())
	r.Use(gin.Logger())

	r.Use(func(c *gin.Context) {
		c.Writer.Header().Set("Access-Control-Allow-Origin", "*")
		c.Writer.Header().Set("Access-Control-Allow-Methods", "POST, GET, OPTIONS, PUT, DELETE")
		c.Writer.Header().Set("Access-Control-Allow-Headers", "Content-Type, Authorization")
		c.Next()
	})

	authHandler := handlers.NewAuthHandler(db, []byte(cfg.JWT.Secret), rabbitMQ)

	public := r.Group("/api")
	{
		public.POST("/register", authHandler.Register)
		public.POST("/login", authHandler.Login)
	}

	protected := r.Group("/api")
	protected.Use(jwt.AuthMiddleware([]byte(cfg.JWT.Secret)))
	{
		protected.POST("/logout", authHandler.Logout)
		protected.GET("/context", getUserContext)
	}

	serverAddr := cfg.Server.Host + ":" + cfg.Server.Port
	log.Printf("Started server on %s", serverAddr)

	srv := &http.Server{
		Addr:    serverAddr,
		Handler: r,
	}

	if err := srv.ListenAndServe(); err != nil && err != http.ErrServerClosed {
		log.Fatal("Server failed to start:", err)
	}
}

func getUserContext(c *gin.Context) {
	userID, _ := c.Get("user_id")
	username, _ := c.Get("username")

	c.JSON(200, gin.H{
		"user_id":  userID,
		"username": username,
	})
}
