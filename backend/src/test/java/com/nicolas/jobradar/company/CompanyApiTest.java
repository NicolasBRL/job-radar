package com.nicolas.jobradar.company;

import com.nicolas.jobradar.TestcontainersConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class CompanyApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CompanyRepository companyRepository;

    @BeforeEach
    void cleanTable() {
        companyRepository.deleteAll();
    }

    private Company givenCompany(String name, Ats ats, String slug) {
        return companyRepository.save(new Company(name, ats, slug));
    }

    private ResultActions postCompany(String json) throws Exception {
        return mockMvc.perform(post("/api/companies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    private ResultActions patchStatus(Long id, String json) throws Exception {
        return mockMvc.perform(patch("/api/companies/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    @Test
    void createsCompanyWhenRequestIsValid() throws Exception {
        postCompany("""
                {"name": "  Affirm ", "ats": "GREENHOUSE", "slug": "affirm"}
                """)
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/companies/")))
                .andExpect(jsonPath("$.name").value("Affirm"))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void rejectsCompanyWhenAtsAndSlugAlreadyExist() throws Exception {
        givenCompany("Affirm", Ats.GREENHOUSE, "affirm");

        postCompany("""
                {"name": "Affirm Canada", "ats": "GREENHOUSE", "slug": "affirm"}
                """)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void createsCompanyWhenSameSlugIsOnAnotherAts() throws Exception {
        givenCompany("Affirm", Ats.GREENHOUSE, "affirm");

        postCompany("""
                {"name": "Affirm", "ats": "ASHBY", "slug": "affirm"}
                """)
                .andExpect(status().isCreated());
    }

    @Test
    void rejectsCompanyWhenNameIsBlank() throws Exception {
        postCompany("""
                {"name": "   ", "ats": "LEVER", "slug": "acme"}
                """)
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsCompanyWhenSlugHasUppercase() throws Exception {
        postCompany("""
                {"name": "Acme", "ats": "LEVER", "slug": "Acme"}
                """)
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsCompanyWhenAtsIsUnknown() throws Exception {
        postCompany("""
                {"name": "Acme", "ats": "WORKDAY", "slug": "acme"}
                """)
                .andExpect(status().isBadRequest());
    }

    @Test
    void listsCompaniesSortedByName() throws Exception {
        givenCompany("Stripe", Ats.GREENHOUSE, "stripe");
        givenCompany("Affirm", Ats.GREENHOUSE, "affirm");
        givenCompany("Lyft", Ats.GREENHOUSE, "lyft");

        mockMvc.perform(get("/api/companies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Affirm"))
                .andExpect(jsonPath("$[1].name").value("Lyft"))
                .andExpect(jsonPath("$[2].name").value("Stripe"));
    }

    @Test
    void deactivatesCompany() throws Exception {
        Long id = givenCompany("Affirm", Ats.GREENHOUSE, "affirm").getId();

        patchStatus(id, """
                {"active": false}
                """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));

        mockMvc.perform(get("/api/companies/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));
    }

    @Test
    void rejectsStatusUpdateWhenActiveIsMissing() throws Exception {
        Long id = givenCompany("Affirm", Ats.GREENHOUSE, "affirm").getId();

        patchStatus(id, "{}")
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsNotFoundWhenCompanyDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/companies/{id}", 999999))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Company 999999 not found"));
    }
}
