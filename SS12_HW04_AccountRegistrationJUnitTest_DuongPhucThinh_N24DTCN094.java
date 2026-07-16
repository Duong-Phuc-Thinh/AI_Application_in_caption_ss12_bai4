package com.abcbank.ekyc;

import com.abcbank.ekyc.controller.AccountRegistrationController;
import com.abcbank.ekyc.dto.AccountRegistrationRequest;
import com.abcbank.ekyc.dto.AccountRegistrationResponse;
import com.abcbank.ekyc.entity.AccountRegistration;
import com.abcbank.ekyc.enums.AccountStatus;
import com.abcbank.ekyc.exception.DuplicateRegistrationException;
import com.abcbank.ekyc.repository.AccountRegistrationRepository;
import com.abcbank.ekyc.service.AccountRegistrationService;
import com.abcbank.ekyc.service.impl.AccountRegistrationServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import jakarta.annotation.Resource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AccountRegistrationUnitTest {

    /**
     * Nhóm test Service:
     * Dùng Mockito để mock Repository, không kết nối database thật.
     */
    @Nested
    @ExtendWith(MockitoExtension.class)
    class AccountRegistrationServiceImplTest {

        @Mock
        private AccountRegistrationRepository accountRegistrationRepository;

        @InjectMocks
        private AccountRegistrationServiceImpl accountRegistrationService;

        @Test
        @DisplayName("Service - Đăng ký thành công khi dữ liệu hợp lệ và không trùng")
        void shouldRegisterSuccessfully_whenRequestIsValid() {
            AccountRegistrationRequest request = new AccountRegistrationRequest(
                    "Nguyen Van An",
                    "0901234567",
                    "an.nguyen@example.com",
                    "012345678901"
            );

            when(accountRegistrationRepository.existsByCitizenId("012345678901")).thenReturn(false);
            when(accountRegistrationRepository.existsByPhone("0901234567")).thenReturn(false);
            when(accountRegistrationRepository.existsByEmail("an.nguyen@example.com")).thenReturn(false);
            when(accountRegistrationRepository.save(any(AccountRegistration.class)))
                    .thenAnswer(invocation -> {
                        AccountRegistration saved = invocation.getArgument(0);
                        saved.setAccountId(1L);
                        return saved;
                    });

            AccountRegistrationResponse response = accountRegistrationService.register(request);

            assertNotNull(response);
            assertEquals(1L, response.accountId());
            assertEquals("PENDING", response.status());
            assertNotNull(response.accountNumber());

            ArgumentCaptor<AccountRegistration> captor = ArgumentCaptor.forClass(AccountRegistration.class);
            verify(accountRegistrationRepository).save(captor.capture());

            AccountRegistration savedEntity = captor.getValue();
            assertEquals("Nguyen Van An", savedEntity.getFullName());
            assertEquals("0901234567", savedEntity.getPhone());
            assertEquals("an.nguyen@example.com", savedEntity.getEmail());
            assertEquals("012345678901", savedEntity.getCitizenId());
            assertEquals(AccountStatus.PENDING, savedEntity.getStatus());
        }

        @Test
        @DisplayName("Service - Ném lỗi khi citizenId bị trùng")
        void shouldThrowException_whenCitizenIdAlreadyExists() {
            AccountRegistrationRequest request = new AccountRegistrationRequest(
                    "Nguyen Van An",
                    "0901234567",
                    "an.nguyen@example.com",
                    "012345678901"
            );

            when(accountRegistrationRepository.existsByCitizenId("012345678901")).thenReturn(true);

            DuplicateRegistrationException exception = assertThrows(
                    DuplicateRegistrationException.class,
                    () -> accountRegistrationService.register(request)
            );

            assertEquals("Citizen ID already exists", exception.getMessage());
            verify(accountRegistrationRepository, never()).save(any());
        }

        @Test
        @DisplayName("Service - Ném lỗi khi phone bị trùng")
        void shouldThrowException_whenPhoneAlreadyExists() {
            AccountRegistrationRequest request = new AccountRegistrationRequest(
                    "Nguyen Van An",
                    "0901234567",
                    "an.nguyen@example.com",
                    "012345678901"
            );

            when(accountRegistrationRepository.existsByCitizenId("012345678901")).thenReturn(false);
            when(accountRegistrationRepository.existsByPhone("0901234567")).thenReturn(true);

            DuplicateRegistrationException exception = assertThrows(
                    DuplicateRegistrationException.class,
                    () -> accountRegistrationService.register(request)
            );

            assertEquals("Phone number already exists", exception.getMessage());
            verify(accountRegistrationRepository, never()).save(any());
        }

        @Test
        @DisplayName("Service - Ném lỗi khi email bị trùng")
        void shouldThrowException_whenEmailAlreadyExists() {
            AccountRegistrationRequest request = new AccountRegistrationRequest(
                    "Nguyen Van An",
                    "0901234567",
                    "an.nguyen@example.com",
                    "012345678901"
            );

            when(accountRegistrationRepository.existsByCitizenId("012345678901")).thenReturn(false);
            when(accountRegistrationRepository.existsByPhone("0901234567")).thenReturn(false);
            when(accountRegistrationRepository.existsByEmail("an.nguyen@example.com")).thenReturn(true);

            DuplicateRegistrationException exception = assertThrows(
                    DuplicateRegistrationException.class,
                    () -> accountRegistrationService.register(request)
            );

            assertEquals("Email already exists", exception.getMessage());
            verify(accountRegistrationRepository, never()).save(any());
        }
    }
}

/**
 * Nhóm test Controller:
 * Dùng MockMvc để kiểm tra validation request và HTTP status.
 *
 * Lưu ý:
 * Class này minh họa cách test Controller ở project Spring Boot.
 * Trong dự án thật, đặt class này trong file riêng:
 * AccountRegistrationControllerTest.java
 */
@WebMvcTest(AccountRegistrationController.class)
class AccountRegistrationControllerTest {

    @Resource
    private MockMvc mockMvc;

    @Resource
    private ObjectMapper objectMapper;

    @MockBean
    private AccountRegistrationService accountRegistrationService;

    @Test
    @DisplayName("Controller - Request hợp lệ trả về HTTP 201")
    void shouldReturnCreated_whenRequestIsValid() throws Exception {
        AccountRegistrationRequest request = new AccountRegistrationRequest(
                "Nguyen Van An",
                "0901234567",
                "an.nguyen@example.com",
                "012345678901"
        );

        AccountRegistrationResponse response = new AccountRegistrationResponse(
                1L,
                "881234567890",
                "PENDING"
        );

        when(accountRegistrationService.register(any(AccountRegistrationRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountId").value(1))
                .andExpect(jsonPath("$.accountNumber").value("881234567890"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    @DisplayName("Controller - fullName rỗng trả về HTTP 400")
    void shouldReturnBadRequest_whenFullNameIsBlank() throws Exception {
        String requestBody = """
                {
                  "fullName": "",
                  "phone": "0901234567",
                  "email": "an.nguyen@example.com",
                  "citizenId": "012345678901"
                }
                """;

        mockMvc.perform(post("/api/v1/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());

        verify(accountRegistrationService, never()).register(any());
    }

    @Test
    @DisplayName("Controller - email sai định dạng trả về HTTP 400")
    void shouldReturnBadRequest_whenEmailIsInvalid() throws Exception {
        String requestBody = """
                {
                  "fullName": "Nguyen Van An",
                  "phone": "0901234567",
                  "email": "invalid-email",
                  "citizenId": "012345678901"
                }
                """;

        mockMvc.perform(post("/api/v1/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());

        verify(accountRegistrationService, never()).register(any());
    }

    @Test
    @DisplayName("Controller - phone sai định dạng trả về HTTP 400")
    void shouldReturnBadRequest_whenPhoneIsInvalid() throws Exception {
        String requestBody = """
                {
                  "fullName": "Nguyen Van An",
                  "phone": "09012abc67",
                  "email": "an.nguyen@example.com",
                  "citizenId": "012345678901"
                }
                """;

        mockMvc.perform(post("/api/v1/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());

        verify(accountRegistrationService, never()).register(any());
    }

    @Test
    @DisplayName("Controller - citizenId không đủ 12 số trả về HTTP 400")
    void shouldReturnBadRequest_whenCitizenIdHasLessThan12Digits() throws Exception {
        String requestBody = """
                {
                  "fullName": "Nguyen Van An",
                  "phone": "0901234567",
                  "email": "an.nguyen@example.com",
                  "citizenId": "01234567890"
                }
                """;

        mockMvc.perform(post("/api/v1/accounts/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());

        verify(accountRegistrationService, never()).register(any());
    }
}
