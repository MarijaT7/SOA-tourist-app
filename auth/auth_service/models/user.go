package models

import (
	"errors"
)

type User struct {
	ID	int	`json:"id"`
	Username	string	`json:"username"`
	Password	string	`json:"-"`
}

type UserLogin struct {
	Username	string	`json:"username" binding:"required"`
	Password	string	`json:"password" binding:"required,min=6"`
}

type UserRegister struct{
	Username	string	`json:"username" binding:"required"`
	Password	string	`json:"password" binding:"required,min=6"`
	PasswordC	string	`json:"password_c" binding:"required,min=6"`
}

func (u* UserRegister) Validate() error {
	if u.Password != u.PasswordC {
		return errors.New("Password mismatch")
	}

	return nil
}
