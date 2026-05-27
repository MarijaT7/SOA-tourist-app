package main

import (
	"log"
	"net/http"
	"net/http/httputil"
	"net/url"
	"strconv"

	"github.com/gorilla/mux"
	"github.com/rs/cors"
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
		Port:	5116,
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


func main(){
	router := mux.NewRouter()
	
	_, rc := http.DefaultClient, router
	SetupRouting(rc, services)

	c := cors.New(cors.Options{
		AllowedOrigins:	[]string{"*"},
		AllowedMethods:	[]string{"GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"},
		AllowedHeaders:	[]string{"X-Requested-With", "Content-Type", "Authorization"},
		ExposedHeaders:	[]string{"Content-Length"},
		MaxAge:	43200, //12h
	})

	log.Fatal(http.ListenAndServe(":8078", c.Handler(router)))
}
