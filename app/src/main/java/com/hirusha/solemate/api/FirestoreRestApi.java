package com.hirusha.solemate.api;

import com.google.gson.JsonObject;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Path;

/**
 * Firestore REST API.
 * Fetches documents over plain HTTPS, bypassing the gRPC-based Firestore SDK.
 * <p>
 * Docs: https://firebase.google.com/docs/firestore/reference/rest/v1/projects.databases.documents/get
 */
public interface FirestoreRestApi {

    @GET("v1/projects/{projectId}/databases/(default)/documents/{collection}/{documentId}")
    Call<JsonObject> getDocument(
            @Path("projectId") String projectId,
            @Path("collection") String collection,
            @Path("documentId") String documentId,
            @Header("Authorization") String authHeader
    );
}