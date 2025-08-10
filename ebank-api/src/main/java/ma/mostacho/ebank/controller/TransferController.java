package ma.mostacho.ebank.controller;

import ma.mostacho.ebank.dto.MessageResponse;
import ma.mostacho.ebank.dto.TransferRequestDTO;
import ma.mostacho.ebank.security.UserDetailsImpl;
import ma.mostacho.ebank.service.TransferService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/transfers")
public class TransferController {

    @Autowired
    private TransferService transferService;

    @PostMapping
    public ResponseEntity<?> createTransfer(
            @RequestBody TransferRequestDTO transferRequest,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        try {
            transferService.executeTransfer(transferRequest, userDetails.getId());
            return ResponseEntity.ok(new MessageResponse("Transfer successful!"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse("Transfer failed: " + e.getMessage()));
        }
    }
}
