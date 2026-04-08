package models

import (
	"time"
	"errors"
)

type User struct {
	ID	int	`json:"id"`
	Username	string	`json:"username"`
	Password	string	`json:"-"`
}

type UserLogin struct {
	Username	string	`json:"username" binding:"required,username"`
	Password	string	`json:"password" binding:"required,min=6"`
}

type UserRegister struct{
	Username	string	`json:"username" binding:"required,username"`
	Password	string	`json:"password" binding:"required,min=6"`
	PasswordC	string	`json:"password" binding:"required,min=6"`
}

func (u* UserRegister) Validate() error {
	if u.Password.MatchString(u.PasswordC){
		return errors.New("Password mismatch")
	}

	return nil
}
