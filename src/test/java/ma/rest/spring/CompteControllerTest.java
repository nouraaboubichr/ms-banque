package ma.rest.spring;

import com.fasterxml.jackson.databind.ObjectMapper;
import ma.rest.spring.repositories.CompteRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.endsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:banque_tests")
@AutoConfigureMockMvc
class CompteControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CompteRepository compteRepository;

    private static final String BASE_URL = "/banque/comptes";

    @Test
    void crudJsonEtXml() throws Exception {
        // Les trois comptes de démonstration sont présents au démarrage.
        mockMvc.perform(get(BASE_URL).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.length()").value(3));

        mockMvc.perform(get(BASE_URL).accept(MediaType.APPLICATION_XML))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML));

        String cree = mockMvc.perform(post(BASE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content("""
                    {"solde":1500.0,"dateCreation":"2024-11-01","type":"COURANT"}
                    """))
            .andExpect(status().isCreated())
            .andExpect(header().exists("Location"))
            .andExpect(jsonPath("$.solde").value(1500.0))
            .andReturn().getResponse().getContentAsString();

        long id = objectMapper.readTree(cree).get("id").asLong();
        try {
            mockMvc.perform(get(BASE_URL + "/" + id).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("COURANT"));

            mockMvc.perform(get(BASE_URL + "/" + id).accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(xpath("/compte/type").string("COURANT"));

            mockMvc.perform(put(BASE_URL + "/" + id)
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .content("""
                        {"solde":1800.0,"dateCreation":"2024-11-01","type":"EPARGNE"}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.solde").value(1800.0));

            mockMvc.perform(put(BASE_URL + "/" + id)
                    .contentType(MediaType.APPLICATION_XML)
                    .accept(MediaType.APPLICATION_XML)
                    .content("""
                        <compte><solde>2000.0</solde><dateCreation>2024-11-01</dateCreation><type>EPARGNE</type></compte>
                        """))
                .andExpect(status().isOk())
                .andExpect(xpath("/compte/solde").number(2000.0));

            mockMvc.perform(delete(BASE_URL + "/" + id))
                .andExpect(status().isOk());

            mockMvc.perform(get(BASE_URL + "/" + id))
                .andExpect(status().isNotFound());

            mockMvc.perform(delete(BASE_URL + "/" + id))
                .andExpect(status().isNotFound());
        } finally {
            if (compteRepository.existsById(id)) compteRepository.deleteById(id);
        }
    }

    @Test
    void creationXml() throws Exception {
        var response = mockMvc.perform(post(BASE_URL)
                .contentType(MediaType.APPLICATION_XML)
                .accept(MediaType.APPLICATION_XML)
                .content("""
                    <compte><solde>1000.0</solde><dateCreation>2024-11-01</dateCreation><type>EPARGNE</type></compte>
                    """))
            .andExpect(status().isCreated())
            .andExpect(xpath("/compte/type").string("EPARGNE"))
            .andReturn().getResponse();

        String location = response.getHeader("Location");
        long id = Long.parseLong(location.substring(location.lastIndexOf('/') + 1));
        try {
            mockMvc.perform(get(BASE_URL + "/" + id).accept(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.solde").value(1000.0));
        } finally {
            compteRepository.deleteById(id);
        }
    }

    @Test
    void compteInvalide() throws Exception {
        mockMvc.perform(post(BASE_URL)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"solde\":1500.0}"))
            .andExpect(status().isBadRequest());
    }
}
