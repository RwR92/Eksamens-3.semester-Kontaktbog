# Eksamens-3.semester-Kontaktbog


## Run it

### Run frontend

Skal køres efter hver kodeændring:
```
docker build -t kontaktbog-frontend ./frontend

docker run --rm -p 8080:80 kontaktbog-frontend
```