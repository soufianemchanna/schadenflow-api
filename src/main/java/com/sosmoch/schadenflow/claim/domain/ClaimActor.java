package com.sosmoch.schadenflow.claim.domain;

import com.sosmoch.schadenflow.core.identity.Performers;

import java.util.UUID;

public record ClaimActor(UUID id, Performers role) {
    public static ClaimActor system(){
        return new ClaimActor(null, Performers.SYSTEM);
    }
    public static ClaimActor client(UUID clientId){
        return new ClaimActor(clientId, Performers.CLIENT);
    }
    public static ClaimActor agent(UUID agentId){
        return new ClaimActor(agentId, Performers.AGENT);
    }
    public static ClaimActor admin(UUID userId){
        return new ClaimActor(userId, Performers.ADMIN);
    }
}
