package de.gravitex.pico_pi_test.controller;

import de.gravitex.pico_pi_test.entity.Ampel;
import de.gravitex.pico_pi_test.service.AmpelService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.view.RedirectView;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@RestController
public class AmpelViewController {

    private final AmpelService service;

    public AmpelViewController(AmpelService service) {
        this.service = service;
    }

    @GetMapping(value = "/dashboard", produces = MediaType.TEXT_HTML_VALUE)
    public String getDashboard() {
        List<Ampel> ampeln = service.getAmpeln().stream()
                .sorted(Comparator.comparing(Ampel::getIdentifier))
                .toList();

        String ampelCardsHtml = ampeln.isEmpty()
                ? "<p class='empty-msg'>Noch keine Ampeln registriert.</p>"
                : ampeln.stream().map(this::renderAmpelCard).collect(Collectors.joining());

        return "<!DOCTYPE html>"
                + "<html lang='de'>"
                + "<head>"
                + "    <meta charset='UTF-8'>"
                + "    <title>Ampel Dashboard</title>"
                + "    <style>"
                + "        body { font-family: system-ui, sans-serif; background: #121212; color: #fff; padding: 2rem; display: flex; flex-direction: column; align-items: center; }"
                + "        header { display: flex; align-items: center; gap: 1.5rem; margin-bottom: 2rem; }"
                + "        button.primary { background: #2563eb; color: #fff; border: none; padding: 0.75rem 1.5rem; font-size: 1rem; border-radius: 8px; cursor: pointer; font-weight: bold; }"
                + "        button.primary:hover { background: #1d4ed8; }"
                + "        .grid { display: flex; flex-wrap: wrap; gap: 2rem; justify-content: center; }"
                + "        .ampel-card { background: #1e1e1e; border-radius: 16px; padding: 1.5rem; display: flex; flex-direction: column; align-items: center; min-width: 180px; cursor: context-menu; border: 1px solid transparent; transition: border-color 0.2s; }"
                + "        .ampel-card:hover { border-color: #3f3f46; }"
                + "        .ampel-title { font-size: 1.2rem; font-weight: bold; margin-bottom: 0.5rem; }"
                + "        .ampel-state { font-size: 0.9rem; color: #a1a1aa; margin-bottom: 1.25rem; }"
                + "        .housing { background: #09090b; padding: 1rem; border-radius: 24px; border: 3px solid #27272a; display: flex; flex-direction: column; gap: 1rem; }"
                + "        .light { width: 64px; height: 64px; border-radius: 50%; background: #27272a; display: flex; align-items: center; justify-content: center; font-size: 0.75rem; color: rgba(255, 255, 255, 0.4); }"
                + "        .light.red.on { background: #ef4444; box-shadow: 0 0 25px #ef4444; color: #fff; }"
                + "        .light.yellow.on { background: #eab308; box-shadow: 0 0 25px #eab308; color: #000; }"
                + "        .light.green.on { background: #22c55e; box-shadow: 0 0 25px #22c55e; color: #000; }"
                + "        .empty-msg { color: #a1a1aa; font-size: 1.1rem; }"
                + "        #context-menu { display: none; position: fixed; z-index: 1000; background: #27272a; border: 1px solid #3f3f46; border-radius: 8px; padding: 0.5rem 0; min-width: 190px; box-shadow: 0 10px 25px rgba(0,0,0,0.6); }"
                + "        #context-menu .menu-header { padding: 0.4rem 1rem; font-size: 0.75rem; color: #a1a1aa; border-bottom: 1px solid #3f3f46; margin-bottom: 0.25rem; }"
                + "        #context-menu button { width: 100%; background: none; border: none; color: #f87171; padding: 0.6rem 1rem; text-align: left; cursor: pointer; font-size: 0.9rem; }"
                + "        #context-menu button:hover { background: #dc2626; color: #fff; }"
                + "    </style>"
                + "</head>"
                + "<body>"
                + "    <header>"
                + "        <h1>Ampel-Übersicht</h1>"
                + "        <form action='/dashboard/switch' method='post'>"
                + "            <button type='submit' class='primary'>Alle umschalten</button>"
                + "        </form>"
                + "    </header>"
                + "    <div class='grid'>"
                + ampelCardsHtml
                + "    </div>"
                + "    <div id='context-menu'>"
                + "        <div class='menu-header' id='menu-title'>Ampel</div>"
                + "        <form id='delete-single-form' method='post'>"
                + "            <button type='submit'>Ampel löschen</button>"
                + "        </form>"
                + "    </div>"
                + "    <script>"
                + "        const menu = document.getElementById('context-menu');"
                + "        const menuTitle = document.getElementById('menu-title');"
                + "        const deleteForm = document.getElementById('delete-single-form');"
                + "        let menuOpen = false;"
                + "        function openContextMenu(event, identifier) {"
                + "            event.preventDefault();"
                + "            menuOpen = true;"
                + "            menuTitle.textContent = 'Ampel: ' + identifier;"
                + "            deleteForm.action = '/dashboard/delete/' + encodeURIComponent(identifier);"
                + "            menu.style.left = event.clientX + 'px';"
                + "            menu.style.top = event.clientY + 'px';"
                + "            menu.style.display = 'block';"
                + "        }"
                + "        document.addEventListener('click', () => {"
                + "            menu.style.display = 'none';"
                + "            menuOpen = false;"
                + "        });"
                + "        setInterval(() => {"
                + "            if (!menuOpen) { window.location.reload(); }"
                + "        }, 2000);"
                + "    </script>"
                + "</body>"
                + "</html>";
    }

    @PostMapping("/dashboard/switch")
    public RedirectView switchAllAndReload() {
        service.switchAmpeln();
        return new RedirectView("/dashboard");
    }

    @PostMapping("/dashboard/delete/{identifier}")
    public RedirectView deleteSingleAndReload(@PathVariable String identifier) {
        service.deleteAmpel(identifier);
        return new RedirectView("/dashboard");
    }

    private String renderAmpelCard(Ampel ampel) {
        return "<div class='ampel-card' oncontextmenu=\"openContextMenu(event, '" + ampel.getIdentifier() + "')\">"
                + "    <div class='ampel-title'>" + ampel.getIdentifier() + "</div>"
                + "    <div class='ampel-state'>Status: " + ampel.getActualState() + "</div>"
                + "    <div class='housing'>"
                + "        <div class='light red " + (ampel.getRed().isOn() ? "on" : "") + "'>GP" + ampel.getRed().getPin() + "</div>"
                + "        <div class='light yellow " + (ampel.getYellow().isOn() ? "on" : "") + "'>GP" + ampel.getYellow().getPin() + "</div>"
                + "        <div class='light green " + (ampel.getGreen().isOn() ? "on" : "") + "'>GP" + ampel.getGreen().getPin() + "</div>"
                + "    </div>"
                + "</div>";
    }
}
