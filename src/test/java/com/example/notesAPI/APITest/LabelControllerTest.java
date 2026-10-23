package com.example.notesAPI.APITest;

import io.restassured.http.Header;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.baseURI;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class LabelControllerTest {
    //test naming convention "method_scenario_expected"

    //todo: add constraint to db to prevent duplicate labelnames, or just alter table for uniqueness in
    // "labelname VARCHAR(50) UNIQUE
    //        COLLATE utf8mb4_0900_as_cs" the last part make it case sensitive
    //todo: add service logic to prevent duplicate labels
    //todo: test for duplicating labels
    //todo: update db to make user id and label id a composite key, bc if not you can just
    // query any label for anyone, this reduced the owenership testing logic and ensure
    // bussiness ruel enforecemt to the lowest level
    //todo add jacoco plugin/dependency to get coverage reposrts

    private static Header authHeader;
    private static int labelID;

    @BeforeAll
    static void setup() {
        String username = "LabelTestUser";
        String email = "LabelTestUser@gmail.com";
        String password = "LabelTestUser123";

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

        //specify base uri
        baseURI = "http://localhost:8080/label";

    }

    ///-----------------------
    /// CREATE LABEL TESTS
    ///-----------------------

    @Test
    @Order(1)
    void createLabel_NoAuthHeader_UnauthorizedResponse() {
        given()
                .when()
                .contentType("application/json")
                .body("""
                        {
                          "label": "sample label"
                        }
                        """)
                .post("/createLabel")
                .then()
                .assertThat()
                .statusCode(401);
    }

    @Test
    @Order(2)
    void createLabel_ProperRequest_SuccessResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                          "label": "sample label"
                        }
                        """)
                .post("/createLabel")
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
    void createLabel_DuplicateLabelName_BadRequestResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                          "label": "sample label"
                        }
                        """)
                .post("/createLabel")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", equalTo("uri=/label/createLabel"))
                .body("status", equalTo(400))
                .body("title", equalTo("Bad Request"))
                .statusCode(400);//bad request
    }

    @Test
    @Order(4)
    void createLabel_BlankLabelName_BadRequestResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                          "label": ""
                        }
                        """)
                .post("/createLabel")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", equalTo("uri=/label/createLabel"))
                .body("status", equalTo(400))
                .body("title", equalTo("Bad Request"))
                .statusCode(400);//bad request
    }

    @Test
    @Order(5)
    void createLabel_EmptyRequestBody_BadRequestResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                        
                        }
                        """)
                .post("/createLabel")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", equalTo("uri=/label/createLabel"))
                .body("status", equalTo(400))
                .body("title", equalTo("Bad Request"))
                .statusCode(400);//bad request
    }

    @Test
    @Order(6)
    void createLabel_LabelNameExceedsMaxCharLimit_BadRequestResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                          "label": "samplelabelsamplelabelsamplelabels(51CharsWithThis)"
                        }
                        """)
                .post("/createLabel")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", equalTo("uri=/label/createLabel"))
                .body("status", equalTo(400))
                .body("title", equalTo("Bad Request"))
                .statusCode(400);//bad request
    }

    ///-----------------------
    /// GET LABEL TESTS
    ///-----------------------

    @Test
    @Order(7)
    void getLabels_NoAuthHeader_UnauthorizedResponse() {
        given()
                .when()
                .contentType("application/json")
                .get("/getLabels")
                .then()
                .assertThat()
                .statusCode(401);
    }

    @Test
    @Order(8)
    void getLabels_JWTProvided_SuccessResponse() {
        labelID = given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                          "label": "sample label"
                        }
                        """)
                .get("/getLabels")
                .then()
                .assertThat()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("message", not(emptyOrNullString()))
                .body("warning", equalTo(null))
                .body("data[0].labelName", equalTo("sample label"))
                .body("data[0].labelID", instanceOf(Integer.class)).extract().path("data[0].labelID");
    }

    ///-----------------------
    /// GET LABEL TESTS
    ///-----------------------

    @Test
    @Order(9)
    void updateLabel_NoAuthHeader_UnauthorizedResponse() {
        given()
                .when()
                .contentType("application/json")
                .body("""
                        {
                          "labelID": %d,
                          "labelName": "Updated sample label"
                        }
                        """.formatted(labelID))
                .patch("/updateLabel")
                .then()
                .assertThat()
                .statusCode(401);
    }

    @Test
    @Order(10)
    void updateLabel_ProperRequest_SuccessResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                          "labelID": %d,
                          "labelName": "Updated sample label"
                        }
                        """.formatted(labelID))
                .patch("/updateLabel")
                .then()
                .assertThat()
                .body("success", equalTo(true))
                .body("message", not(emptyOrNullString()))
                .body("warning", equalTo(null))
                .body("data", equalTo(null))
                .statusCode(200);
    }

    @Test
    @Order(11)
    void updateLabel_UpdatingLabelNameWithItsCurrentName_SuccessResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                          "labelID": %d,
                          "labelName": "Updated sample label"
                        }
                        """.formatted(labelID))
                .patch("/updateLabel")
                .then()
                .assertThat()
                .body("success", equalTo(true))
                .body("message", equalTo(null))
                .body("warning", not(emptyOrNullString()))
                .body("data", equalTo(null))
                .statusCode(200);
    }

    @Test
    @Order(12)
    void updateLabel_BlankLabelID_BadRequestResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                          "labelID": "",
                          "labelName": "Updated sample label"
                        }
                        """)
                .patch("/updateLabel")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", equalTo("uri=/label/updateLabel"))
                .body("status", equalTo(400))
                .body("title", equalTo("Bad Request"))
                .statusCode(400);//bad request
    }

    @Test
    @Order(13)
    void updateLabel_BlankLabelName_BadRequestResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                          "labelID": %d,
                          "labelName": ""
                        }
                        """.formatted(labelID))
                .patch("/updateLabel")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", equalTo("uri=/label/updateLabel"))
                .body("status", equalTo(400))
                .body("title", equalTo("Bad Request"))
                .statusCode(400);//bad request
    }

    @Test
    @Order(14)
    void updateLabel_BlankRequestBody_BadRequestResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                        }
                        """)
                .patch("/updateLabel")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", equalTo("uri=/label/updateLabel"))
                .body("status", equalTo(400))
                .body("title", equalTo("Bad Request"))
                .statusCode(400);//bad request;
    }

    @Test
    @Order(15)
    void updateLabel_RequestToUpdateAnotherUsersLabel_NotFoundResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                          "labelID": "1",
                          "labelName": "interesting facts"
                        }
                        """)
                .patch("/updateLabel")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", equalTo("uri=/label/updateLabel"))
                .body("status", equalTo(404))
                .body("title", equalTo("Not Found"))
                .statusCode(404);//bad request;
    }

    //this test runs after the label is deleted
    @Test
    @Order(18)
    void updateLabel_UpdateNonExistingLabel_NotFoundResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                          "labelID": %d,
                          "labelName": "Updated sample label"
                        }
                        """.formatted(labelID))
                .patch("/updateLabel")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", equalTo("uri=/label/updateLabel"))
                .body("status", equalTo(404))
                .body("title", equalTo("Not Found"))
                .statusCode(404);//bad request;
    }


    ///-----------------------
    /// GET LABEL TESTS
    ///-----------------------

    @Test
    @Order(16)
    void deleteLabel_NoAuthHeader_UnauthorizedResponse() {
        given()
                .when()
                .contentType("application/json")
                .body("""
                        {
                          "labelID": %d
                        }
                        """.formatted(labelID))
                .delete("/deleteLabel")
                .then()
                .assertThat()
                .statusCode(401);
    }

    @Test
    @Order(17)
    void deleteLabel_ProperRequest_SuccessResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                          "labelID": %d
                        }
                        """.formatted(labelID))
                .delete("/deleteLabel")
                .then()
                .assertThat()
                .body("success", equalTo(true))
                .body("message", not(emptyOrNullString()))
                .body("warning", equalTo(null))
                .body("data", equalTo(null))
                .statusCode(200);
    }

    // update label test (see update label section)

    @Test
    @Order(19)
    void deleteLabel_BlankLabelID_BadRequestResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                          "labelID": ""
                        }
                        """)
                .delete("/deleteLabel")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", equalTo("uri=/label/deleteLabel"))
                .body("status", equalTo(400))
                .body("title", equalTo("Bad Request"))
                .statusCode(400);//bad request
    }

    @Test
    @Order(20)
    void deleteLabel_BlankRequestBody_BadRequestResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                        }
                        """)
                .delete("/deleteLabel")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", equalTo("uri=/label/deleteLabel"))
                .body("status", equalTo(400))
                .body("title", equalTo("Bad Request"))
                .statusCode(400);//bad request
    }

    @Test
    @Order(21)
    void deleteLabel_RequestToDeleteAnotherUsersLabel_NotFoundResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                          "labelID": "1",
                          "labelName": "interesting facts"
                        }
                        """)
                .delete("/deleteLabel")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", equalTo("uri=/label/deleteLabel"))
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

                .then() //what needs to be asserted/validated/tested for correctness
                .assertThat()
                .statusCode(200); //ok
    }
}