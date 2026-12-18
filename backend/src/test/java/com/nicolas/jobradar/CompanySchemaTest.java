package com.nicolas.jobradar;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class CompanySchemaTest {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanTable() {
        jdbcTemplate.update("DELETE FROM company");
    }

    private void insertCompany(String name, String ats, String slug) {
        jdbcTemplate.update(
                "INSERT INTO company (name, ats, slug) VALUES (?, ?, ?)",
                name, ats, slug);
    }

    @Test
    void rejectsCompanyWhenAtsAndSlugAlreadyExist() {
        insertCompany("Affirm", "GREENHOUSE", "affirm");

        assertThatThrownBy(() -> insertCompany("Affirm Canada", "GREENHOUSE", "affirm"))
                .isInstanceOf(DuplicateKeyException.class);
    }

    @Test
    void rejectsCompanyWhenAtsIsUnknown() {
        assertThatThrownBy(() -> insertCompany("Acme", "WORKDAY", "acme"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
