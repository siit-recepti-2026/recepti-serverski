package rs.ac.uns.ftn.siit.recepti.admin;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

//Prijave sadrzaja za administratora; /api/admin/** je u SecurityConfig dozvoljen samo ulozi ADMINISTRATOR (S2-13)
@RestController
@RequestMapping("/api/admin/prijave")
@RequiredArgsConstructor
public class AdminPrijaveController {
    private final AdminPrijaveService service;

    @GetMapping
    public List<AdminPrijavaOdgovor> pregled() {
        return service.pregled();
    }
}