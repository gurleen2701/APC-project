package in.apcProject.moneymanager.controller;

import in.apcProject.moneymanager.dto.AuthDTO;
import in.apcProject.moneymanager.dto.ProfileDTO;
import in.apcProject.moneymanager.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    @PostMapping("/register")
    public ResponseEntity<ProfileDTO> registerProfile(@RequestBody ProfileDTO profileDTO) {
        ProfileDTO registeredProfile = profileService.registerProfile(profileDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(registeredProfile);
    }

    // Removed /activate completely 🚫

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthDTO authDTO) {
        try {
            ProfileDTO loggedInUser = profileService.login(authDTO);
            return ResponseEntity.ok(loggedInUser);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    "Invalid email or password"
            );
        }
    }

    @GetMapping("/profile/{id}")
    public ResponseEntity<ProfileDTO> getPublicProfile(@PathVariable Long id) {
        ProfileDTO profileDTO = profileService.getPublicProfile(id);
        return ResponseEntity.ok(profileDTO);
    }
}
