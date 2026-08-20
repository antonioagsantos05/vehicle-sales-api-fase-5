package br.com.fiap.vehicles.api;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController public class RootController { @GetMapping("/") Map<String,String> root(){return Map.of("status","ok","service","revenda-veiculos");} }
