package br.com.fiap.vehicles;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.*;
import java.util.concurrent.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@Testcontainers @SpringBootTest @AutoConfigureMockMvc class SalesFlowIT {
 @Container static PostgreSQLContainer<?> postgres=new PostgreSQLContainer<>("postgres:16-alpine");
 @DynamicPropertySource static void properties(DynamicPropertyRegistry r){r.add("spring.datasource.url",postgres::getJdbcUrl);r.add("spring.datasource.username",postgres::getUsername);r.add("spring.datasource.password",postgres::getPassword);r.add("app.reservation.duration",()->"PT0.2S");r.add("app.reservation.expiration-delay",()->"100");}
 @Autowired MockMvc mvc; @Autowired ObjectMapper json; @Autowired JdbcTemplate jdbc;
 @BeforeEach void clean(){jdbc.execute("TRUNCATE sales, vehicles, buyers RESTART IDENTITY CASCADE");}
 @Test void completeFlowAndOrdering() throws Exception {long buyer=buyer();long expensive=vehicle("80000.00");long cheap=vehicle("20000.00");mvc.perform(get("/vehicles/available")).andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(cheap));long sale=reserve(expensive,buyer);mvc.perform(post("/sales/{id}/generate-payment",sale)).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("PAYMENT_PENDING"));mvc.perform(post("/sales/{id}/confirm-payment",sale)).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("PAID"));mvc.perform(post("/sales/{id}/complete",sale)).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("COMPLETED"));mvc.perform(get("/vehicles/sold")).andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(expensive));}
 @Test void onlyOneConcurrentReservationWins() throws Exception {long buyer=buyer();long vehicle=vehicle("50000");ExecutorService pool=Executors.newFixedThreadPool(2);CountDownLatch start=new CountDownLatch(1);Callable<Integer> call=()->{start.await();return mvc.perform(post("/sales/reserve").contentType(MediaType.APPLICATION_JSON).content("{\"vehicleId\":"+vehicle+",\"buyerId\":"+buyer+"}")).andReturn().getResponse().getStatus();};Future<Integer>a=pool.submit(call),b=pool.submit(call);start.countDown();assertThat(java.util.List.of(a.get(),b.get())).containsExactlyInAnyOrder(201,409);pool.shutdown();}
 @Test void unpaidReservationExpiresAndVehicleReturns() throws Exception {long buyer=buyer();long vehicle=vehicle("40000");long sale=reserve(vehicle,buyer);mvc.perform(post("/sales/{id}/generate-payment",sale)).andExpect(status().isOk());Thread.sleep(500);mvc.perform(get("/vehicles/available")).andExpect(status().isOk()).andExpect(jsonPath("$[?(@.id == "+vehicle+")]" ).exists());mvc.perform(get("/sales/{id}",sale)).andExpect(jsonPath("$.status").value("EXPIRED"));}
 private long buyer() throws Exception {String body="{\"fullName\":\"Maria Silva\",\"cpf\":\"12345678909\",\"email\":\"m"+System.nanoTime()+"@example.com\",\"phone\":\"11999990000\",\"birthDate\":\"1990-05-20\",\"addressStreet\":\"Rua A\",\"addressNumber\":\"1\",\"addressCity\":\"São Paulo\",\"addressState\":\"SP\",\"addressZipCode\":\"01234567\"}";return id(mvc.perform(post("/buyers").contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isCreated()).andExpect(jsonPath("$.cpf").value("***.***.***-09")).andReturn().getResponse().getContentAsString());}
 private long vehicle(String price)throws Exception{return id(mvc.perform(post("/vehicles").contentType(MediaType.APPLICATION_JSON).content("{\"brand\":\"VW\",\"model\":\"Gol\",\"year\":2020,\"color\":\"Prata\",\"price\":"+price+"}")).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());}
 private long reserve(long v,long b)throws Exception{return id(mvc.perform(post("/sales/reserve").contentType(MediaType.APPLICATION_JSON).content("{\"vehicleId\":"+v+",\"buyerId\":"+b+"}")).andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());}
 private long id(String body)throws Exception{JsonNode n=json.readTree(body);return n.get("id").asLong();}
}
