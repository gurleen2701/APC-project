package in.apcProject.moneymanager.service;

import in.apcProject.moneymanager.dto.AuthDTO;
import in.apcProject.moneymanager.dto.ProfileDTO;
import in.apcProject.moneymanager.entity.ProfileEntity;
import in.apcProject.moneymanager.repository.ProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final ProfileRepository profileRepository;

    // --- REGISTER ---
    public ProfileDTO registerProfile(ProfileDTO profileDTO) {
        // Prevent duplicate email
        profileRepository.findByEmail(profileDTO.getEmail())
                .ifPresent(profile -> {
                    throw new RuntimeException("Email already registered");
                });

        ProfileEntity newProfile = toEntity(profileDTO);
        ProfileEntity saved = profileRepository.save(newProfile);
        return toDTO(saved);
    }

    // --- LOGIN (plain text) ---
    public ProfileDTO login(AuthDTO authDTO) {
        ProfileEntity profile = profileRepository.findByEmail(authDTO.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        if (!profile.getPassword().equals(authDTO.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        return toDTO(profile);
    }

    // --- PUBLIC PROFILE ---
    public ProfileDTO getPublicProfile(Long id) {
        ProfileEntity profile = profileRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Profile not found"));
        return toDTO(profile);
    }

    // --- MAPPERS ---
    private ProfileEntity toEntity(ProfileDTO profileDTO) {
        return ProfileEntity.builder()
                .id(profileDTO.getId())
                .fullName(profileDTO.getFullName())
                .email(profileDTO.getEmail())
                .password(profileDTO.getPassword()) // plain text (⚠ insecure)
                .profileImageUrl(profileDTO.getProfileImageUrl())
                .createdAt(profileDTO.getCreatedAt())
                .updatedAt(profileDTO.getUpdatedAt())
                .build();
    }

    private ProfileDTO toDTO(ProfileEntity profileEntity) {
        return ProfileDTO.builder()
                .id(profileEntity.getId())
                .fullName(profileEntity.getFullName())
                .email(profileEntity.getEmail())
                .profileImageUrl(profileEntity.getProfileImageUrl())
                .createdAt(profileEntity.getCreatedAt())
                .updatedAt(profileEntity.getUpdatedAt())
                .build();
    }
}
