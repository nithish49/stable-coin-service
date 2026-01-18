package com.example.stablecoin;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/token")
public class StablecoinController {

    private final StablecoinService service;

    public StablecoinController(StablecoinService service) {
        this.service = service;
    }

    @PostMapping("/mint")
    public String mint(@RequestParam String account, @RequestParam long amount) throws Exception {
        return service.mintTo(account, amount);
    }

    @PostMapping("/burn")
    public String burn(@RequestParam String account, @RequestParam long amount) throws Exception {
        return service.burn(account, amount);
    }

    @GetMapping("/balance")
    public long balance(@RequestParam String account) throws Exception {
        return service.getBalance(account);
    }
}
