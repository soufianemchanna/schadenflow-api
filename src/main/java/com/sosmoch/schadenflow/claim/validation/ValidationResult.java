package com.sosmoch.schadenflow.claim.validation;

sealed interface ValidationResult {
    record Pass() implements ValidationResult{}
    record Reject(String code, String reason) implements ValidationResult{}
    record NeedInfo(String code, String message) implements ValidationResult{}

    static ValidationResult pass(){
        return new Pass();
    }

    static ValidationResult reject(String code, String reason){
        return new Reject(code, reason);
    }

    static ValidationResult needInfo(String code, String message){
        return new NeedInfo(code, message);
    }
}
