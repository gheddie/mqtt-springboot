package de.gravitex.pico_pi_test;

import com.fasterxml.jackson.databind.ObjectMapper;
import de.gravitex.pico_pi_test.controller.AmpelController;
import de.gravitex.pico_pi_test.entity.Ampel;
import de.gravitex.pico_pi_test.entity.AmpelStatusDescriptor;
import de.gravitex.pico_pi_test.entity.PinSchaltung;
import de.gravitex.pico_pi_test.service.AmpelService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AmpelController.class)
class AmpelControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AmpelService ampelService;

    /**
     * Testet die Registrierung einer neuen Ampel über POST /api/register.
     * Geprüft wird:
     * - Ob der JSON-Request-Body korrekt in ein Ampel-Objekt deserialisiert wird.
     * - Ob der Service exakt einmal zur Registrierung aufgerufen wird.
     * - Ob der HTTP-Statuscode 201 (Created) sowie das registrierte Objekt im Response-Body zurückgegeben werden.
     */
    @Test
    void registerAmpel_shouldReturnCreated() throws Exception {
        Ampel ampel = new Ampel();
        ampel.setIdentifier("AMPEL-1");

        when(ampelService.register(any(Ampel.class))).thenReturn(ampel);

        mockMvc.perform(post("/api/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ampel)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.identifier").value("AMPEL-1"));

        verify(ampelService, times(1)).register(any(Ampel.class));
    }

    /**
     * Testet das Abrufen aller registrierten Ampeln über GET /api/ampeln.
     * Geprüft wird:
     * - Ob die vom Service gelieferte Liste korrekt als JSON-Array serialisiert wird.
     * - Ob der HTTP-Statuscode 200 (OK) zurückgegeben wird und die Elemente (hier der Identifier) übereinstimmen.
     */
    @Test
    void getAllAmpeln_shouldReturnList() throws Exception {
        Ampel ampel = new Ampel();
        ampel.setIdentifier("AMPEL-1");

        when(ampelService.getAmpeln()).thenReturn(List.of(ampel));

        mockMvc.perform(get("/api/ampeln"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].identifier").value("AMPEL-1"));
    }

    /**
     * Testet die Abfrage des aktuellen Schaltzustands (Enum) einer spezifischen Ampel über GET /api/ampeln/{identifier}/status.
     * Geprüft wird:
     * - Ob die Pfadvariable {identifier} korrekt an den Service übergeben wird.
     * - Ob der Statuscode 200 (OK) sowie der Enum-Wert als JSON-String (z. B. "GO") zurückgegeben werden.
     */
    @Test
    void getAmpelStatus_shouldReturnStatusDescriptor() throws Exception {
        Ampel ampelMock = mock(Ampel.class);
        when(ampelMock.getActualState()).thenReturn(AmpelStatusDescriptor.GO);
        when(ampelService.getAmpelById("AMPEL-1")).thenReturn(ampelMock);

        mockMvc.perform(get("/api/ampeln/AMPEL-1/status"))
                .andExpect(status().isOk())
                .andExpect(content().string("\"GO\""));
    }

    /**
     * Testet die Abfrage der lesbaren Status-Zeichenkette einer Ampel über GET /api/ampeln/{identifier}/statusstring.
     * Geprüft wird:
     * - Ob die Pfadvariable {identifier} ausgewertet und die Methode toStatusString() der Ampel aufgerufen wird.
     * - Ob der Rückgabewert als reiner Text mit HTTP-Statuscode 200 (OK) ausgeliefert wird.
     */
    @Test
    void getStatusString_shouldReturnPlainString() throws Exception {
        Ampel ampelMock = mock(Ampel.class);
        when(ampelMock.toStatusString()).thenReturn("AMPEL-1: GO");
        when(ampelService.getAmpelById("AMPEL-1")).thenReturn(ampelMock);

        mockMvc.perform(get("/api/ampeln/AMPEL-1/statusstring"))
                .andExpect(status().isOk())
                .andExpect(content().string("AMPEL-1: GO"));
    }

    /**
     * Testet die Abfrage aller aktuellen Pin-Schaltungen über GET /api/pins.
     * Geprüft wird:
     * - Ob die Liste der PinSchaltung-Objekte aus dem Service korrekt als JSON-Array serialisiert wird.
     * - Ob der HTTP-Statuscode 200 (OK) zurückgegeben wird und die Pin-Nummern korrekt enthalten sind.
     */
    @Test
    void getPinSchaltungen_shouldReturnPinsList() throws Exception {
        PinSchaltung pinMock = mock(PinSchaltung.class);
        when(pinMock.getPin()).thenReturn(17);
        when(ampelService.getPinSchaltungen()).thenReturn(List.of(pinMock));

        mockMvc.perform(get("/api/pins"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].pin").value(17));
    }

    /**
     * Testet das manuelle Weiterschalten aller Ampeln über POST /api/switch.
     * Geprüft wird:
     * - Ob der Endpunkt den HTTP-Statuscode 200 (OK) zurückgibt.
     * - Ob der Aufruf sauber an die Methode switchAmpeln() des Services delegiert wird.
     */
    @Test
    void switchAmpeln_shouldReturnOkAndInvokeService() throws Exception {
        mockMvc.perform(post("/api/switch"))
                .andExpect(status().isOk());

        verify(ampelService, times(1)).switchAmpeln();
    }
}
