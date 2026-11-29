package com.example.notesAPI.APITest;

import io.restassured.http.Header;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.baseURI;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.Matchers.equalTo;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class UITemplateControllerTest {

    private static Header authHeader;
    private static int templateID;

    @BeforeAll
    static void setup(){
        String username = "UITemplateTestUser";
        String email = "UITemplateTestUser@gmail.com";
        String password = "UITemplateTestUser123";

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
        baseURI = "http://localhost:8080/uitemplate";
    }

    ///----------------------------
    /// CREATE UI TEMPLATE TESTS
    ///-----------------------------

    @Test
    @Order(1)
    void createTemplate_NoAuthProvided_UnauthorizedResponse() {
        given()
                .when()
                .contentType("application/json")
                .body("""
                        {
                          "templateName": "MyTemplate",
                          "templateDetails": "<TBD>"
                        }
                        """)
                .post("/createTemplate")
                .then()
                .assertThat()
                .statusCode(401);
    }

    @Test
    @Order(2)
    void createTemplate_ProperRequest_SuccessResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                          "templateName": "MyTemplate",
                          "templateDetails": "<TBD>"
                        }
                        """)
                .post("/createTemplate")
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
    void createTemplate_BlankLabelTemplateName_BadRequestResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                          "templateName": "",
                          "templateDetails": "<TBD>"
                        }
                        """)
                .post("/createTemplate")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", containsString("/uitemplate/createTemplate"))
                .body("status", equalTo(400))
                .body("title", equalTo("Bad Request"))
                .statusCode(400);//bad request
    }

    @Test
    @Order(4)
    void createTemplate_BlankLabelTemplateDetails_BadRequestResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                          "templateName": "MyTemplate",
                          "templateDetails": ""
                        }
                        """)
                .post("/createTemplate")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", containsString("/uitemplate/createTemplate"))
                .body("status", equalTo(400))
                .body("title", equalTo("Bad Request"))
                .statusCode(400);//bad request
    }

    @Test
    @Order(5)
    void createTemplate_EmptyRequestBody_BadRequestResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                        
                        }
                        """)
                .post("/createTemplate")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", containsString("/uitemplate/createTemplate"))
                .body("status", equalTo(400))
                .body("title", equalTo("Bad Request"))
                .statusCode(400);//bad request
    }

    @Test
    @Order(6)
    void createTemplate_TemplateNameExceedsMaxCharLimit_BadRequestResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                         "templateName": "templateu(26CharsWithThis)",
                         "templateDetails": "<TBD>"
                        }
                        """)
                .post("/createTemplate")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", containsString("/uitemplate/createTemplate"))
                .body("status", equalTo(400))
                .body("title", equalTo("Bad Request"))
                .statusCode(400);//bad request
    }

    ///------------------------
    /// GET UI TEMPLATE TESTS
    ///------------------------

    @Test
    @Order(7)
    void getTemplate_NoAuthProvided_UnauthorizedResponse() {
        given()
                .when()
                .contentType("application/json")
                .get("/getTemplates")
                .then()
                .assertThat()
                .statusCode(401);
    }

    @Test
    @Order(8)
    void getTemplate_ProperRequest_SuccessResponse() {
       templateID = given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .get("/getTemplates")
                .then()
                .assertThat()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("message", not(emptyOrNullString()))
                .body("warning", equalTo(null))
                .body("data", not(equalTo(null))).extract().path("data[0].templateID");
    }

    ///----------------------------------
    /// UPDATE UI TEMPLATE DETAILS TESTS
    ///----------------------------------

    @Test
    @Order(9)
    void updateTemplateDetails_NoAuthProvided_UnauthorizedResponse() {
        given()
                .when()
                .contentType("application/json")
                .body("""
                        {
                          "templateID": %d,
                          "newInfo": "<NEW TBD>"
                        }
                        """.formatted(templateID))
                .patch("/updateTemplateDetails")
                .then()
                .assertThat()
                .statusCode(401);
    }
    
    @Test
    @Order(10)
    void updateTemplateDetails_ProperRequest_SuccessResponse(){
        given()
                .when()
                .contentType("Application/Json")
                .header(authHeader)
                .body("""
                        {
                          "templateID": %d,
                          "newInfo": "<NEW TBD>"
                        }
                        """.formatted(templateID))
                .patch("/updateTemplateDetails")
                .then()
                .assertThat()
                .body("success", equalTo(true))
                .body("message", not(emptyOrNullString()))
                .body("warning", equalTo(null))
                .body("data", equalTo(null))
                .statusCode(200); //ok
    }

    @Test
    @Order(11)
    void updateTemplateDetails_BlankTemplateID_BadRequest(){
        given()
                .when()
                .contentType("Application/Json")
                .header(authHeader)
                .body("""
                        {
                          "templateID": ,
                          "newInfo": "<NEW TBD>"
                        }
                        """)
                .patch("/updateTemplateDetails")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", containsString("/uitemplate/updateTemplateDetails"))
                .body("status", equalTo(400))
                .body("title", equalTo("Bad Request"))
                .statusCode(400);//bad request;
    }

    @Test
    @Order(12)
    void updateTemplateDetails_NullTemplateID_BadRequest(){
        given()
                .when()
                .contentType("Application/Json")
                .header(authHeader)
                .body("""
                        {
                          "templateID": null ,
                          "newInfo": "<NEW TBD>"
                        }
                        """)
                .patch("/updateTemplateDetails")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", containsString("/uitemplate/updateTemplateDetails"))
                .body("status", equalTo(400))
                .body("title", equalTo("Bad Request"))
                .statusCode(400);//bad request;
    }

    @Test
    @Order(13)
    void updateTemplateDetails_TemplateIDDoesntBelongToUser_NotFound(){
        given()
                .when()
                .contentType("Application/Json")
                .header(authHeader)
                .body("""
                        {
                          "templateID": %d,
                          "newInfo": "<NEW TBD>"
                        }
                        """.formatted(templateID-1))
                .patch("/updateTemplateDetails")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", containsString("/uitemplate/updateTemplateDetails"))
                .body("status", equalTo(404))
                .body("title", equalTo("Not Found"))
                .statusCode(404);//bad request;
    }

    @Test
    @Order(14)
    void updateTemplateDetails_BlankNewInfo_BadRequest(){
        given()
                .when()
                .contentType("Application/Json")
                .header(authHeader)
                .body("""
                        {
                          "templateID": %d,
                          "newInfo": ""
                        }
                        """.formatted(templateID))
                .patch("/updateTemplateDetails")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", containsString("/uitemplate/updateTemplateDetails"))
                .body("status", equalTo(400))
                .body("title", equalTo("Bad Request"))
                .statusCode(400);//bad request;
    }

    @Test
    @Order(15)
    void updateTemplateDetails_NullNewInfo_BadRequest(){
        given()
                .when()
                .contentType("Application/Json")
                .header(authHeader)
                .body("""
                        {
                          "templateID": %d,
                          "newInfo": null
                        }
                        """.formatted(templateID))
                .patch("/updateTemplateDetails")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", containsString("/uitemplate/updateTemplateDetails"))
                .body("status", equalTo(400))
                .body("title", equalTo("Bad Request"))
                .statusCode(400);//bad request;
    }

    @Test
    @Order(16)
    void updateTemplateDetails_BlankRequestBody_BadRequest(){
        given()
                .when()
                .contentType("Application/Json")
                .header(authHeader)
                .body("""
                        {
                        }
                        """)
                .patch("/updateTemplateDetails")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", containsString("/uitemplate/updateTemplateDetails"))
                .body("status", equalTo(400))
                .body("title", equalTo("Bad Request"))
                .statusCode(400);//bad request;
    }

    //This Test runs after the template is deleted
    @Test
    @Order(30)
    void updateTemplateDetails_UpdateNonExistentTemplate_NotFoundResponse(){
        given()
                .when()
                .contentType("Application/Json")
                .header(authHeader)
                .body("""
                        {
                          "templateID": %d,
                          "newInfo": "<NEW TBD>"
                        }
                        """.formatted(templateID))
                .patch("/updateTemplateDetails")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", containsString("/uitemplate/updateTemplateDetails"))
                .body("status", equalTo(404))
                .body("title", equalTo("Not Found"))
                .statusCode(404);//not found;
    }

    ///----------------------------------
    /// UPDATE UI TEMPLATE NAME TESTS
    ///----------------------------------

    @Test
    void updateTemplateName() {
    }

    @Test
    @Order(17)
    void updateTemplateName_NoAuthProvided_UnauthorizedResponse() {
        given()
                .when()
                .contentType("application/json")
                .body("""
                        {
                          "templateID": %d,
                          "newInfo": "<NEW TBD>"
                        }
                        """.formatted(templateID))
                .patch("/updateTemplateName")
                .then()
                .assertThat()
                .statusCode(401);
    }

    @Test
    @Order(18)
    void updateTemplateName_ProperRequest_SuccessResponse(){
        given()
                .when()
                .contentType("Application/Json")
                .header(authHeader)
                .body("""
                        {
                          "templateID": %d,
                          "newInfo": "<NEW TBD>"
                        }
                        """.formatted(templateID))
                .patch("/updateTemplateName")
                .then()
                .assertThat()
                .body("success", equalTo(true))
                .body("message", not(emptyOrNullString()))
                .body("warning", equalTo(null))
                .body("data", equalTo(null))
                .statusCode(200); //ok
    }

    @Test
    @Order(19)
    void updateTemplateName_BlankTemplateID_BadRequest(){
        given()
                .when()
                .contentType("Application/Json")
                .header(authHeader)
                .body("""
                        {
                          "templateID": ,
                          "newInfo": "<NEW TBD>"
                        }
                        """)
                .patch("/updateTemplateName")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", containsString("/uitemplate/updateTemplateName"))
                .body("status", equalTo(400))
                .body("title", equalTo("Bad Request"))
                .statusCode(400);//bad request;
    }

    @Test
    @Order(20)
    void updateTemplateName_NullTemplateID_BadRequest(){
        given()
                .when()
                .contentType("Application/Json")
                .header(authHeader)
                .body("""
                        {
                          "templateID": null ,
                          "newInfo": "<NEW TBD>"
                        }
                        """)
                .patch("/updateTemplateName")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", containsString("/uitemplate/updateTemplateName"))
                .body("status", equalTo(400))
                .body("title", equalTo("Bad Request"))
                .statusCode(400);//bad request;
    }

    @Test
    @Order(21)
    void updateTemplateName_TemplateIDDoesntBelongToUser_NotFound(){
        given()
                .when()
                .contentType("Application/Json")
                .header(authHeader)
                .body("""
                        {
                          "templateID": %d ,
                          "newInfo": "<NEW TBD>"
                        }
                        """.formatted(templateID-1))
                .patch("/updateTemplateName")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", containsString("/uitemplate/updateTemplateName"))
                .body("status", equalTo(404))
                .body("title", equalTo("Not Found"))
                .statusCode(404);//bad request;
    }

    @Test
    @Order(22)
    void updateTemplateName_BlankNewInfo_BadRequest(){
        given()
                .when()
                .contentType("Application/Json")
                .header(authHeader)
                .body("""
                        {
                          "templateID": %d,
                          "newInfo": ""
                        }
                        """.formatted(templateID))
                .patch("/updateTemplateName")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", containsString("/uitemplate/updateTemplateName"))
                .body("status", equalTo(400))
                .body("title", equalTo("Bad Request"))
                .statusCode(400);//bad request;
    }

    @Test
    @Order(23)
    void updateTemplateName_NullNewInfo_BadRequest(){
        given()
                .when()
                .contentType("Application/Json")
                .header(authHeader)
                .body("""
                        {
                          "templateID": %d,
                          "newInfo": null
                        }
                        """.formatted(templateID))
                .patch("/updateTemplateName")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", containsString("/uitemplate/updateTemplateName"))
                .body("status", equalTo(400))
                .body("title", equalTo("Bad Request"))
                .statusCode(400);//bad request;
    }

    @Test
    @Order(24)
    void updateTemplateName_BlankRequestBody_BadRequest(){
        given()
                .when()
                .contentType("Application/Json")
                .header(authHeader)
                .body("""
                        {
                        }
                        """)
                .patch("/updateTemplateName")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", containsString("/uitemplate/updateTemplateName"))
                .body("status", equalTo(400))
                .body("title", equalTo("Bad Request"))
                .statusCode(400);//bad request;
    }

    //This Test runs after the template is deleted
    @Test
    @Order(31)
    void updateTemplateName_UpdateNonExistentTemplate_NotFoundResponse(){
        given()
                .when()
                .contentType("Application/Json")
                .header(authHeader)
                .body("""
                        {
                          "templateID": %d,
                          "newInfo": "<NEW TBD>"
                        }
                        """.formatted(templateID))
                .patch("/updateTemplateName")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", containsString("/uitemplate/updateTemplateName"))
                .body("status", equalTo(404))
                .body("title", equalTo("Not Found"))
                .statusCode(404);//not found;
    }

    ///----------------------------
    /// DELETE UI TEMPLATE TESTS
    ///----------------------------

    @Test
    @Order(25)
    void deleteTemplate_NoAuthHeader_UnauthorizedResponse() {
        given()
                .when()
                .contentType("application/json")
                .body("""
                        {
                          "templateID": %d
                        }
                        """.formatted(templateID))
                .delete("/deleteUserTemplate")
                .then()
                .assertThat()
                .statusCode(401);
    }

    @Test
    @Order(26)
    void deleteTemplate_BlankTemplateID_BadRequestResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                          "templateID": 
                        }
                        """)
                .delete("/deleteUserTemplate")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", containsString("/uitemplate/deleteUserTemplate"))
                .body("status", equalTo(400))
                .body("title", equalTo("Bad Request"))
                .statusCode(400);//bad request
    }

    @Test
    @Order(27)
    void deleteTemplate_BlankRequestBody_BadRequestResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                        }
                        """)
                .delete("/deleteUserTemplate")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", containsString("/uitemplate/deleteUserTemplate"))
                .body("status", equalTo(400))
                .body("title", equalTo("Bad Request"))
                .statusCode(400);//bad request
    }

    @Test
    @Order(28)
    void deleteLabel_RequestToDeleteAnotherUsersTemplate_NotFoundResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                          "templateID": %d
                        }
                        """.formatted(templateID-1))
                .delete("/deleteUserTemplate")
                .then()
                .assertThat()
                .body("detail", not(emptyOrNullString()))
                .body("instance", containsString("/uitemplate/deleteUserTemplate"))
                .body("status", equalTo(404))
                .body("title", equalTo("Not Found"))
                .statusCode(404);//bad request;
    }

    @Test
    @Order(29)
    void deleteTemplate_ProperRequest_SuccessResponse() {
        given()
                .when()
                .contentType("application/json")
                .header(authHeader)
                .body("""
                        {
                          "templateID": %d
                        }
                        """.formatted(templateID))
                .delete("/deleteUserTemplate")
                .then()
                .assertThat()
                .body("success", equalTo(true))
                .body("message", not(emptyOrNullString()))
                .body("warning", equalTo(null))
                .body("data", equalTo(null))
                .statusCode(200);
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