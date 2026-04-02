package main

import (
	"database/sql"
	"fmt"
	"log"
	_ "github.com/lib/pq"
)

func main(){
	connStr := "user=admin1 password=admin dbname=soa_db sslmode=disable"

	db, err := sql.Open("postgres", connStr)
	if err != nil {
		log.Fatal(err)
	}
	defer db.Close()

	err = db.Ping()
	if err != nil {
		log.Fatal(err)
	}

	fmt.Println("Connected")
	updateUser(db, 3, "test3", "t")
}

func addUser(db *sql.DB, new_username, new_password string){
	insertSQL := `insert into users (username, password) values ($1, $2)`

	_, err := db.Exec(insertSQL, new_username, new_password)
	if err != nil {
		log.Fatalf("Failed to insert into users: %w", err)
	}
	fmt.Println("Registered successuffuly")
}

func getUser(db *sql.DB){
	rows, err := db.Query("select * from users;")
	if err != nil {
		log.Fatalf("Failed to read users: %w", err)
	}
	defer rows.Close()

	for rows.Next(){
		var id int
		var username, password string
		if err := rows.Scan(&username, &password, &id); err != nil{
			log.Fatal(err)
		}
		fmt.Println("ID: %d, username: %s, password: %s\n", id, username, password)
	}
}

func updateUser(db *sql.DB, user_id int, new_username, new_password string){
	updateSQL := `update users set username = $2, password = $3 where id = $1;`

	_, err := db.Exec(updateSQL, user_id, new_username, new_password)
	if err != nil{
		log.Fatalf("Failed to update user: %w", err)
	}

	fmt.Println("User updated")
}

func deleteUser(db *sql.DB, user_id int){
	deleteSQL := `delete from users where id = $1`

	_,err := db.Exec(deleteSQL, user_id)
	if err != nil{
		log.Fatalf("Failed to delete user: %w", err)
	}

	fmt.Println("User deleted")
}

func test(test string){
	fmt.Println("Called from another: ", test)
}
