package de.gravitex.pico_pi_test.controller;

import de.gravitex.pico_pi_test.entity.Ampel;
import de.gravitex.pico_pi_test.entity.Led;
import de.gravitex.pico_pi_test.exception.AmpelException;
import de.gravitex.pico_pi_test.service.AmpelService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.view.RedirectView;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Comparator;
import java.util.stream.Collectors;

@RestController
public class AmpelViewController {

    private final AmpelService service;

    @Value("${ampel.min_frequency:2}")
    private int minFrequency;

    @Value("${ampel.max_frequency:60}")
    private int maxFrequency;

    public AmpelViewController(AmpelService service) {
        this.service = service;
    }

    @GetMapping(value = "/dashboard", produces = MediaType.TEXT_HTML_VALUE)
    public String getDashboard() {
        String cards = service.getAmpeln().stream()
                .sorted(Comparator.comparing(Ampel::getIdentifier))
                .map(this::renderCard)
                .collect(Collectors.joining());

        if (cards.isEmpty()) cards = "<p>Keine Ampeln registriert.</p>";

        int currentSec = Math.max(minFrequency, Math.min(maxFrequency, extractSeconds(service.getCurrentCron())));

        return "<!DOCTYPE html><html><head><meta charset='UTF-8'><title>Ampeln</title><style>"
                + "body{font-family:sans-serif;background:#121212;color:#fff;text-align:center;padding:2rem}"
                + ".controls{display:flex;gap:1rem;justify-content:center;align-items:center;flex-wrap:wrap;margin:1rem 0}"
                + ".slider-box{background:#1e1e1e;padding:.5rem 1rem;border-radius:8px;display:inline-flex;align-items:center;gap:.8rem;border:1px solid #333}"
                + "input[type=range]{cursor:pointer;accent-color:#2563eb}"
                + ".grid{display:flex;gap:1.5rem;justify-content:center;flex-wrap:wrap;margin-top:2rem}"
                + ".card{background:#1e1e1e;padding:1rem;border-radius:12px;cursor:context-menu;border:1px solid transparent}"
                + ".card.defect{border-color:#ef4444}"
                + ".box{background:#000;padding:.8rem;border-radius:16px;display:flex;flex-direction:column;gap:.6rem;margin-top:.5rem}"
                + ".l{width:45px;height:45px;border-radius:50%;background:#333;line-height:45px;font-size:.7rem;color:#777}"
                + ".r.on{background:#ef4444;color:#fff}.y.on{background:#eab308;color:#000}.g.on{background:#22c55e;color:#000}"
                + "@keyframes blink{50%{opacity:.25}}.blink{animation:blink 1s infinite}"
                + ".btn{background:#2563eb;color:#fff;border:none;padding:.55rem 1rem;border-radius:6px;text-decoration:none;cursor:pointer;font-size:.9rem}"
                + "#menu{display:none;position:fixed;background:#27272a;border:1px solid #444;padding:.4rem;border-radius:6px;text-align:left}"
                + "#menu button{display:block;width:100%;background:none;border:none;padding:.4rem .8rem;cursor:pointer;text-align:left}"
                + "#menu button:hover{background:#3f3f46}"
                + "</style></head><body>"
                + "<h1>Ampel-Übersicht</h1>"
                + "<div class='controls'>"
                + "<a href='/dashboard/create' class='btn'>+ Neu</a>"
                + "<form action='/dashboard/switch' method='post' style='margin:0'><button class='btn'>Alle umschalten</button></form>"
                + "<form action='/dashboard/cron' method='post' class='slider-box' style='margin:0'>"
                + "<label for='secRange'>Takt (" + minFrequency + "–" + maxFrequency + "s):</label>"
                + "<input type='range' id='secRange' name='seconds' min='" + minFrequency + "' max='" + maxFrequency + "' value='" + currentSec + "' "
                + "oninput=\"dragging=true;document.getElementById('secVal').textContent=this.value+'s'\" "
                + "onchange='this.form.submit()'>"
                + "<b id='secVal' style='min-width:2.2rem'>" + currentSec + "s</b>"
                + "</form>"
                + "</div>"
                + "<div class='grid'>" + cards + "</div>"
                + "<div id='menu'>"
                + "<form id='swForm' method='post'><button style='color:#fff'>Umschalten</button></form>"
                + "<form id='defForm' method='post'><button style='color:#facc15'>Als defekt markieren</button></form>"
                + "<form id='delForm' method='post' onsubmit=\"return confirm('Ampel \\'' + currentId + '\\' wirklich löschen?')\">"
                + "<button style='color:#f87171'>Löschen</button>"
                + "</form>"
                + "</div>"
                + "<script>"
                + "let open=false,dragging=false,currentId='';const m=document.getElementById('menu'),sf=document.getElementById('swForm'),deff=document.getElementById('defForm'),df=document.getElementById('delForm');"
                + "function ctx(e,id,ok){e.preventDefault();open=true;currentId=id;const enc=encodeURIComponent(id);sf.action='/dashboard/switch/'+enc;sf.style.display=ok?'block':'none';deff.action='/dashboard/defect/'+enc;deff.style.display=ok?'block':'none';df.action='/dashboard/delete/'+enc;m.style.left=e.clientX+'px';m.style.top=e.clientY+'px';m.style.display='block';}"
                + "document.onclick=()=>{m.style.display='none';open=false};"
                + "setInterval(()=>{if(!open&&!dragging)location.reload()},2000);"
                + "</script></body></html>";
    }

    @PostMapping("/dashboard/cron")
    public RedirectView updateCron(@RequestParam int seconds) {
        int clamped = Math.max(minFrequency, Math.min(maxFrequency, seconds));
        String cron = (clamped == 60) ? "0 * * * * *" : "*/" + clamped + " * * * * *";
        service.updateCron(cron);
        return new RedirectView("/dashboard");
    }

    @GetMapping(value = "/dashboard/create", produces = MediaType.TEXT_HTML_VALUE)
    public String getCreateForm(@RequestParam(required = false) String error) {
        String err = (error != null) ? "<p style='color:#f87171'>" + error + "</p>" : "";
        return "<!DOCTYPE html><html><head><meta charset='UTF-8'><title>Neue Ampel</title><style>"
                + "body{font-family:sans-serif;background:#121212;color:#fff;display:flex;justify-content:center;padding:3rem}"
                + "form{background:#1e1e1e;padding:1.5rem;border-radius:12px;display:flex;flex-direction:column;gap:.8rem;width:250px}"
                + "input{padding:.5rem;border-radius:4px;border:1px solid #444;background:#000;color:#fff}"
                + "</style></head><body>"
                + "<form action='/dashboard/create' method='post'><h3>Neue Ampel</h3>" + err
                + "<input name='identifier' placeholder='Name' required>"
                + "<input type='number' name='redPin' placeholder='Rot Pin' min='0' required>"
                + "<input type='number' name='yellowPin' placeholder='Gelb Pin' min='0' required>"
                + "<input type='number' name='greenPin' placeholder='Grün Pin' min='0' required>"
                + "<button type='submit' style='background:#16a34a;color:#fff;border:none;padding:.6rem;border-radius:6px;cursor:pointer'>Speichern</button>"
                + "<a href='/dashboard' style='color:#aaa;text-align:center;font-size:.85rem'>Abbrechen</a>"
                + "</form></body></html>";
    }

    @PostMapping("/dashboard/create")
    public RedirectView create(@RequestParam String identifier, @RequestParam Integer redPin,
                               @RequestParam Integer yellowPin, @RequestParam Integer greenPin) {
        try {
            Led r = new Led(); r.setPin(redPin);
            Led y = new Led(); y.setPin(yellowPin);
            Led g = new Led(); g.setPin(greenPin);
            Ampel a = new Ampel();
            a.setIdentifier(identifier.trim());
            a.setRed(r); a.setYellow(y); a.setGreen(g);
            service.register(a);
            return new RedirectView("/dashboard");
        } catch (AmpelException e) {
            return new RedirectView("/dashboard/create?error=" + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8));
        }
    }

    @PostMapping("/dashboard/switch")
    public RedirectView switchAll() {
        service.switchAmpeln();
        return new RedirectView("/dashboard");
    }

    @PostMapping("/dashboard/switch/{id}")
    public RedirectView switchSingle(@PathVariable String id) {
        service.switchAmpel(id);
        return new RedirectView("/dashboard");
    }

    @PostMapping("/dashboard/defect/{id}")
    public RedirectView markDefect(@PathVariable String id) {
        service.ampelDeaktivieren(id);
        return new RedirectView("/dashboard");
    }

    @PostMapping("/dashboard/delete/{id}")
    public RedirectView delete(@PathVariable String id) {
        service.deleteAmpel(id);
        return new RedirectView("/dashboard");
    }

    private int extractSeconds(String cron) {
        if (cron == null) return 10;
        if (cron.startsWith("0 ")) return 60;
        if (cron.startsWith("*/")) {
            try {
                return Integer.parseInt(cron.substring(2).split(" ")[0]);
            } catch (NumberFormatException ignored) {
            }
        }
        return 10;
    }

    private String renderCard(Ampel a) {
        String cardClass = a.isOk() ? "card" : "card defect";
        String statusHtml = a.isOk()
                ? "<small>" + a.getActualState() + "</small>"
                : "<small style='color:#ef4444;font-weight:bold'>DEFEKT</small>";
        String yellowClass = "l y" + (a.getYellow().isOn() ? " on" : "") + (!a.isOk() ? " blink" : "");

        return "<div class='" + cardClass + "' oncontextmenu=\"ctx(event,'" + a.getIdentifier() + "'," + a.isOk() + ")\">"
                + "<b>" + a.getIdentifier() + "</b><br>" + statusHtml
                + "<div class='box'>"
                + "<div class='l r " + (a.getRed().isOn() ? "on" : "") + "'>GP" + a.getRed().getPin() + "</div>"
                + "<div class='" + yellowClass + "'>GP" + a.getYellow().getPin() + "</div>"
                + "<div class='l g " + (a.getGreen().isOn() ? "on" : "") + "'>GP" + a.getGreen().getPin() + "</div>"
                + "</div></div>";
    }
}
