# === Faza 1: generisanje proto koda ===
FROM golang:1.22-alpine AS proto-builder

# Instaliraj protoc i potrebne alate
RUN apk add --no-cache protobuf-dev git
RUN go install google.golang.org/protobuf/cmd/protoc-gen-go@v1.34.0 && \
    go install google.golang.org/grpc/cmd/protoc-gen-go-grpc@v1.3.0

WORKDIR /proto
# Kopiraj .proto fajl
COPY proto/tour.proto .

# Generiši Go kod
RUN mkdir -p generated && \
    protoc \
      --go_out=generated --go_opt=paths=source_relative \
      --go-grpc_out=generated --go-grpc_opt=paths=source_relative \
      tour.proto

# === Faza 2: build aplikacije ===
FROM golang:1.22-alpine AS builder
WORKDIR /app
COPY go.mod go.sum ./
RUN go mod download
COPY . .
COPY --from=proto-builder /proto/generated ./proto/
RUN go build -o main .

# === Faza 3: finalni kontejner ===
FROM alpine:latest
WORKDIR /app
COPY --from=builder /app/main .
EXPOSE 8078
CMD ["./main"]