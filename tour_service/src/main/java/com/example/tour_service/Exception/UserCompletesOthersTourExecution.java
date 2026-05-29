package com.example.tour_service.Exception;

public class UserCompletesOthersTourExecution extends RuntimeException {
    public UserCompletesOthersTourExecution(Long tourExecutionId) { super("Izvrsavanje ture sa ID=" + tourExecutionId + " nije dostupno ovom korisniku, jer nije njegovo!"); }
}
