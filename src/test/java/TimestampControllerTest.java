import example.org.TimestampApplication;
import example.org.repository.TimestampRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import org.springframework.boot.test.mock.mockito.MockBean;

import static org.mockito.ArgumentMatchers.any;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;


import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ActiveProfiles("test")
@WebMvcTest
@ContextConfiguration(classes = TimestampApplication.class)
public class TimestampControllerTest {

    @Autowired
    MockMvc mvc;

    @MockBean
    TimestampRepository repository;

    @Test
    @DisplayName("Endpoint check: default params")
    public void shouldReturnOkWithDefaultParams() throws Exception {
        when(repository.findAll(any(Pageable.class)))
                .thenReturn((Page.empty(PageRequest.of(0, 10))));
        mvc.perform(get("/timestamps")).andExpect(status().isOk());
    }

    @Test
    @DisplayName("Endpoint check: size > 100")
    public void shouldReturnBadRequestWithLargeSize() throws Exception {
        mvc.perform(get("/timestamps").param("size", "101")).andExpect(status().isBadRequest());
    }


    @Test
    @DisplayName("Endpoint check: page < 0")
    public void shouldReturnBadRequestWithNegativePage() throws Exception {
        mvc.perform(get("/timestamps").param("page", "-1")).andExpect(status().isBadRequest());
    }
}
