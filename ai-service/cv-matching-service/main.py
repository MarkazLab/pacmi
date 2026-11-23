
from fastapi import FastAPI

app = FastAPI(
    title="Job Matching AI Service",
    description="Service d'analyse de CV et de matching d'offres",
    version="0.1.0"
)

@app.get("/health")
def health():
    return {
        "status": "UP",
        "service": "cv-matching-service"
    }

@app.get("/")
def root():
    return {
        "message": "Job Matching AI Service is running"
    }
