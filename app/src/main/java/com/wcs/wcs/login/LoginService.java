package com.wcs.wcs.login;

import retrofit.http.GET;
import retrofit.http.Query;


public interface LoginService {
    @GET("api/values")
    LoginResult getvalues(@Query("id") String id);

}
