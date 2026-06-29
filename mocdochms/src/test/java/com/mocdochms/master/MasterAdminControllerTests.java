package com.mocdochms.master;

import static org.assertj.core.api.Assertions.assertThat;

import com.mocdochms.MocdochmsApplication;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;

@SpringBootTest(classes = MocdochmsApplication.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class MasterAdminControllerTests {

	@Autowired
	private Environment environment;

	@Test
	void rendersDepartmentMasterScreen() throws Exception {
		String port = environment.getRequiredProperty("local.server.port");
		HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/master/department")).GET().build();
		HttpResponse<String> response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());

		assertThat(response.statusCode()).isEqualTo(200);
		String body = response.body();
		assertThat(body).contains("Department Master");
		assertThat(body).contains("Add New");
	}

	@Test
	void rendersCorporateCreateFormFragment() throws Exception {
		String port = environment.getRequiredProperty("local.server.port");
		HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/master/corporate/new")).GET().build();
		HttpResponse<String> response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());

		assertThat(response.statusCode()).isEqualTo(200);
		String body = response.body();
		assertThat(body).contains("Create");
		assertThat(body).contains("Corporate Master");
		assertThat(body).contains("Corporate Code");
		assertThat(body).contains("Credit Limit");
	}
}
