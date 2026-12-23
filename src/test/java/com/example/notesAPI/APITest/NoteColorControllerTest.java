package com.example.notesAPI.APITest;

import io.restassured.http.Header;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.baseURI;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class NoteColorControllerTest {

    private static int noteColorID;
    private static Header authHeader;

    @BeforeAll
    static void setUp() {
        String username = "NoteColorTestUser";
        String email = "NoteColorUser@gmail.com";
        String password = "NoteColorTestUser123";

        //create new user to test labels
        given()
                .when()
                .contentType("application/json")
                .body("""
                        {
                            "username":"%s",
                            "email":"%s",
                            "userPassword":"%s"
                        }
                        """.formatted(username, email, password))
                .post("http://localhost:8080/user/createUser")
                .then() //what needs to be asserted/validated/tested for correctness
                .assertThat()
                .statusCode(200); //ok


        //get user JWT
        String authToken = given()
                .when()
                .contentType("application/json")
                .body("""
                        {
                            "email":"%s",
                            "userPassword":"%s"
                        }
                        """.formatted(email, password))
                .post("http://localhost:8080/user/login")
                .then() //what needs to be asserted/validated/tested for correctness
                .assertThat()
                .statusCode(200) //ok
                .body(not(emptyOrNullString())).extract().body().asString();

        authHeader = new Header("Authorization", "Bearer " + authToken);

        baseURI = "http://localhost:8080/noteColor";
    }

    ///-----------------------
    /// CREATE NOTECOLOR TESTS
    ///-----------------------

    @Test
    @Order(1)
    void createNoteColor_NoAuthHeader_UnauthorizedResponse() {
        given()
                .when()
                .contentType("application/json")
                .body("""
                        {
                            "colorHex":"#b5a2c8"
                        }
                        """)
                .post("/createColor")
                .then()
                .assertThat()
                .statusCode(401);
    }

    @Test
    @Order(2)
    void createNoteColor_ProperRequest_SuccessResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                            "colorHex":"#b5a2c8"
                        }
                        """)
                .post("/createColor")
                .then()
                .assertThat()
                .body("success", equalTo(true))
                .body("message", not(emptyOrNullString()))
                .body("warning", equalTo(null))
                .body("data", equalTo(null))
                .statusCode(200);
    }


    @Test
    @Order(3)
    void createNoteColor_BlankColorHex_BadRequestResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                            "colorHex":""
                        }
                        """)
                .post("/createColor")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", containsString("/noteColor/createColor"))
                .body("status", equalTo(400))
                .body("title", equalTo("Bad Request"))
                .statusCode(400);//bad request
    }

    @Test
    @Order(4)
    void createNoteColor_EmptyRequestBody_BadRequestResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                        
                        }
                        """)
                .post("/createColor")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", containsString("/noteColor/createColor"))
                .body("status", equalTo(400))
                .body("title", equalTo("Bad Request"))
                .statusCode(400);//bad request
    }

    @Test
    @Order(5)
    void createNoteColor_ColorHexExceedsMaxCharLimit_BadRequestResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                             "colorHex":"#b5a2c8(9)"
                         }
                        """)
                .post("/createColor")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", containsString("/noteColor/createColor"))
                .body("status", equalTo(400))
                .body("title", equalTo("Bad Request"))
                .statusCode(400);//bad request
    }

    ///-----------------------
    /// GET NOTECOLOR TESTS
    ///-----------------------

    @Test
    @Order(6)
    void getNoteColor_NoAuthHeader_UnauthorizedResponse() {
        given()
                .when()
                .contentType("application/json")
                .get("/getColors")
                .then()
                .assertThat()
                .statusCode(401);
    }

    @Test
    @Order(7)
    void getNoteColor_JWTProvided_SuccessResponse() {
        noteColorID = given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .get("/getColors")
                .then()
                .assertThat()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("message", not(emptyOrNullString()))
                .body("warning", equalTo(null))
                .body("data[0].colorHEX", equalTo("#b5a2c8"))
                .body("data[0].colorID", instanceOf(Integer.class)).extract().path("data[0].colorID");
    }

    ///---------------------------
    /// UPDATE NOTECOLOR TESTS
    ///---------------------------

    @Test
    @Order(8)
    void updateNoteColor_NoAuthHeader_UnauthorizedResponse() {
        given()
                .when()
                .contentType("application/json")
                .body("""
                        {
                            "colorID": %d,
                            "newColor":"#000080"
                        }
                        """.formatted(noteColorID))
                .patch("/updateColor")
                .then()
                .assertThat()
                .statusCode(401);
    }

    @Test
    @Order(9)
    void updateNoteColor_ProperRequest_SuccessResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                            "colorID": %d,
                            "newColor":"#000080"
                        }
                        """.formatted(noteColorID))
                .patch("/updateColor")
                .then()
                .assertThat()
                .body("success", equalTo(true))
                .body("message", not(emptyOrNullString()))
                .body("warning", equalTo(null))
                .body("data", equalTo(null))
                .statusCode(200);
    }

    @Test
    @Order(10)
    void updateNoteColor_UpdatingColorHexWithItsCurrentHex_SuccessResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                            "colorID": %d,
                            "newColor":"#000080"
                        }
                        """.formatted(noteColorID))
                .patch("/updateColor")
                .then()
                .assertThat()
                .body("success", equalTo(true))
                .body("message", not(equalTo(null)))
                .body("data", equalTo(null))
                .statusCode(200);
//               todo .body("warning", not(emptyOrNullString()))
    }

    @Test
    @Order(11)
    void updateNoteColor_BlankColorID_BadRequestResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                            "colorID": ,
                            "newColor":"#000080"
                        }
                        """)
                .patch("/updateColor")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", containsString("/noteColor/updateColor"))
                .body("status", equalTo(400))
                .body("title", equalTo("Bad Request"))
                .statusCode(400);//bad request
    }

    @Test
    @Order(12)
    void updateNoteColor_BlankNewColor_BadRequestResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                            "colorID": %d,
                            "newColor":""
                        }
                        """.formatted(noteColorID))
                .patch("/updateColor")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", containsString("/noteColor/updateColor"))
                .body("status", equalTo(400))
                .body("title", equalTo("Bad Request"))
                .statusCode(400);//bad request
    }

    @Test
    @Order(13)
    void updateNoteColor_BlankRequestBody_BadRequestResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                        }
                        """)
                .patch("/updateColor")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", containsString("/noteColor/updateColor"))
                .body("status", equalTo(400))
                .body("title", equalTo("Bad Request"))
                .statusCode(400);//bad request;
    }

    @Test
    @Order(14)
    void updateNoteColor_RequestToUpdateAnotherUsersNoteColor_NotFoundResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                            "colorID": %d,
                            "newColor":"#000080"
                        }
                        """.formatted(noteColorID-1))
                .patch("/updateColor")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", containsString("/noteColor/updateColor"))
                .body("status", equalTo(404))
                .body("title", equalTo("Not Found"))
                .statusCode(404);//not found;
    }

    //this test runs after the label is deleted
    @Test
    @Order(17)
    void updateNoteColor_UpdateNonExistingNoteColor_NotFoundResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                            "colorID": %d,
                            "newColor":"#000080"
                        }
                        """.formatted(noteColorID+1))
                .patch("/updateColor")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", containsString("/noteColor/updateColor"))
                .body("status", equalTo(404))
                .body("title", equalTo("Not Found"))
                .statusCode(404);//bad request;
    }


    ///-----------------------
    /// DELETE NOTECOLOR TESTS
    ///-----------------------

    @Test
    @Order(15)
    void deleteNoteColor_NoAuthHeader_UnauthorizedResponse() {
        given()
                .when()
                .contentType("application/json")
                .body("""
                        {
                            "colorID": %d,
                        }
                        """.formatted(noteColorID))
                .delete("/deleteColor")
                .then()
                .assertThat()
                .statusCode(401);
    }

    @Test
    @Order(16)
    void deleteNoteColor_ProperRequest_SuccessResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                           "colorID": %d
                        }
                        """.formatted(noteColorID))
                .delete("/deleteColor")
                .then()
                .assertThat()
                .body("success", equalTo(true))
                .body("message", not(emptyOrNullString()))
                .body("warning", equalTo(null))
                .body("data", equalTo(null))
                .statusCode(200);
    }

    // here is where the update label test will run (see update label section)

    @Test
    @Order(18)
    void deleteNoteColor_BlankColorID_BadRequestResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                            "colorID":
                        }
                        """)
                .delete("/deleteColor")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", containsString("/noteColor/deleteColor"))
                .body("status", equalTo(400))
                .body("title", equalTo("Bad Request"))
                .statusCode(400);//bad request
    }

    @Test
    @Order(19)
    void deleteNoteColor_BlankRequestBody_BadRequestResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                        }
                        """)
                .delete("/deleteColor")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", containsString("/noteColor/deleteColor"))
                .body("status", equalTo(400))
                .body("title", equalTo("Bad Request"))
                .statusCode(400);//bad request
    }

    @Test
    @Order(20)
    void deleteNoteColor_RequestToDeleteAnotherUsersNoteColor_NotFoundResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                           "colorID": %d
                        }
                        """.formatted(3))//number of dummy data notecolor id
                .delete("/deleteColor")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", containsString("/noteColor/deleteColor"))
                .body("status", equalTo(404))
                .body("title", equalTo("Not Found"))
                .statusCode(404);//bad request;
    }


    @AfterAll
    static void deleteUser(){
        given()

                .when()
                .contentType("application/json")
                .header(authHeader)
                .delete("http://localhost:8080/user/deleteUser")

                .then()
                .assertThat()
                .statusCode(200); //ok
    }
}