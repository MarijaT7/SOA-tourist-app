package main

import (
	"context"
    "encoding/json"
	"strings"
	"log"
	"net/http"
	"net/http/httputil"
	"net/url"
	"strconv"

	"github.com/gorilla/mux"
	"github.com/rs/cors"
	pb "Wartoffe/go-api-gateway/proto"
    "google.golang.org/grpc"
    "google.golang.org/grpc/credentials/insecure"
)

type Service struct {
	Name	string
	URL	string
	Port	int
	Enabled	bool
}

var services = map[string]Service{
	"auth-service": {
		Name:	"auth-service",
		URL:	"auth-service",
		Port:	8079,
		Enabled:	true,
	},
	"follower-service": {
		Name:	"follower-service",
		URL:	"follower-service",
		Port:	8082,
		Enabled:	true,
	},
	"blog-service": {
		Name:	"blog-service",
		URL:	"blog-service",
		Port:	8080,
		Enabled:	true,
	},
	"stakeholder-service": {
		Name:	"stakeholder-service",
		URL:	"stakeholder-service",
		Port:	8081,
		Enabled:	true,
	},
	"tour-service": {
		Name:	"tour-service",
		URL:	"tour-service",
		Port:	8083,
		Enabled:	true,
	},
}

func SetupRouting(router *mux.Router, services map[string]Service) *mux.Router{
	for _, service := range services {
		if ! service.Enabled{
			continue
		}

		path := "/" + service.Name + "/{everything:.*}"
        svc := service

		router.Path(path).Methods("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS").HandlerFunc(func(w http.ResponseWriter, r *http.Request){
			vars := mux.Vars(r)
			tail := vars["everything"]

			target := &url.URL{
				Scheme: "http",
				Host: svc.URL + ":" + strconv.Itoa(svc.Port),
				Path: "/" + tail,
			}

            log.Printf("gateway got %s %s from %s", r.Method, r.URL.Path, r.RemoteAddr)
            log.Printf("forwarding to %s", target.String())
			proxy(w, r, target)
		}).Name(svc.Name)
	}

	return router
}

func proxy(w http.ResponseWriter, r *http.Request, target *url.URL) {
    p := httputil.NewSingleHostReverseProxy(target)
    p.Director = func(req *http.Request) {
        req.URL.Scheme = target.Scheme
        req.URL.Host = target.Host
        req.URL.Path = target.Path
        req.Host = target.Host
    }
    p.ModifyResponse = func(resp *http.Response) error {
        resp.Header.Del("Access-Control-Allow-Origin")
        resp.Header.Del("Access-Control-Allow-Methods")
        resp.Header.Del("Access-Control-Allow-Headers")
        resp.Header.Del("Access-Control-Allow-Credentials")
        return nil
    }
    p.ServeHTTP(w, r)
}

var keyPointClient pb.KeyPointGrpcClient
var tourDurationClient pb.TourDurationGrpcClient

func initGrpcClient() {
    conn, err := grpc.NewClient(
        "tour-service:9090",                          // ime servisa iz docker-compose
        grpc.WithTransportCredentials(insecure.NewCredentials()),
    )
    if err != nil {
        log.Fatalf("gRPC konekcija neuspešna: %v", err)
    }
    keyPointClient = pb.NewKeyPointGrpcClient(conn)
	tourDurationClient = pb.NewTourDurationGrpcClient(conn)
}

// Handler koji prima HTTP zahtev, zove gRPC, vraća JSON
func createKeyPointHandler(w http.ResponseWriter, r *http.Request) {
    // Izvuci token iz Authorization headera
    authHeader := r.Header.Get("Authorization")
    if !strings.HasPrefix(authHeader, "Bearer ") {
        http.Error(w, "Missing token", http.StatusUnauthorized)
        return
    }
    token := strings.TrimPrefix(authHeader, "Bearer ")

    // Parsiraj JSON body
    var body struct {
        TourId      int64   `json:"tourId"`
        Name        string  `json:"name"`
        Description string  `json:"description"`
        ImageUrl    string  `json:"imageUrl"`
        Latitude    float64 `json:"latitude"`
        Longitude   float64 `json:"longitude"`
    }
    if err := json.NewDecoder(r.Body).Decode(&body); err != nil {
        http.Error(w, "Bad request", http.StatusBadRequest)
        return
    }

    // gRPC poziv
    resp, err := keyPointClient.CreateKeyPoint(context.Background(), &pb.CreateKeyPointRequest{
        TourId:      body.TourId,
        Name:        body.Name,
        Description: body.Description,
        ImageUrl:    body.ImageUrl,
        Latitude:    body.Latitude,
        Longitude:   body.Longitude,
        JwtToken:    token,
    })
    if err != nil {
        log.Printf("gRPC greška: %v", err)
        http.Error(w, "Service error", http.StatusInternalServerError)
        return
    }

    if !resp.Success {
        http.Error(w, resp.Message, http.StatusBadRequest)
        return
    }

    // Vrati JSON odgovor klijentu
    w.Header().Set("Content-Type", "application/json")
    json.NewEncoder(w).Encode(map[string]interface{}{
        "id":          resp.Id,
        "tourId":      resp.TourId,
        "name":        resp.Name,
        "description": resp.Description,
        "imageUrl":    resp.ImageUrl,
        "latitude":    resp.Latitude,
        "longitude":   resp.Longitude,
    })
}

func addTourDurationHandler(w http.ResponseWriter, r *http.Request) {
    authHeader := r.Header.Get("Authorization")
    if !strings.HasPrefix(authHeader, "Bearer ") {
        http.Error(w, "Missing token", http.StatusUnauthorized)
        return
    }
    token := strings.TrimPrefix(authHeader, "Bearer ")

    var body struct {
        TourId          int64  `json:"tourId"`
        TransportType   string `json:"transportType"`
        DurationMinutes int32  `json:"durationMinutes"`
    }
    if err := json.NewDecoder(r.Body).Decode(&body); err != nil {
        http.Error(w, "Bad request", http.StatusBadRequest)
        return
    }

    resp, err := tourDurationClient.AddTourDuration(context.Background(), &pb.AddTourDurationRequest{
        TourId:          body.TourId,
        TransportType:   body.TransportType,
        DurationMinutes: body.DurationMinutes,
        JwtToken:        token,
    })
    if err != nil {
        log.Printf("gRPC greška: %v", err)
        http.Error(w, "Service error", http.StatusInternalServerError)
        return
    }

    if !resp.Success {
        http.Error(w, resp.Message, http.StatusBadRequest)
        return
    }

    w.Header().Set("Content-Type", "application/json")
    json.NewEncoder(w).Encode(map[string]interface{}{
        "tourId":          resp.TourId,
        "transportType":   resp.TransportType,
        "durationMinutes": resp.DurationMinutes,
    })
}


func main(){
	initGrpcClient()

	router := mux.NewRouter()
	
	_, rc := http.DefaultClient, router
	SetupRouting(rc, services)

	router.Path("/tour-service/api/keypoints/create").
        Methods("POST").
        HandlerFunc(createKeyPointHandler)
	
	router.Path("/tour-service/api/tour-durations").
    	Methods("POST").
    	HandlerFunc(addTourDurationHandler)

	c := cors.New(cors.Options{
		AllowedOrigins:	[]string{"*"},
		AllowedMethods:	[]string{"GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"},
		AllowedHeaders:	[]string{"X-Requested-With", "Content-Type", "Authorization"},
		ExposedHeaders:	[]string{"Content-Length"},
		MaxAge:	43200, //12h
	})

	log.Fatal(http.ListenAndServe(":8078", c.Handler(router)))
}
