package kdg.be.prog6.platformadmin.adapter.in;

import kdg.be.prog6.common.events.PriceRangeCriteriaUpdatedEvent;
import kdg.be.prog6.platformadmin.port.in.GetPriceCriteriaHistoryQuery;
import kdg.be.prog6.platformadmin.port.in.UpdatePriceCriteriaUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/admin/pricing")
public class PlatformAdminController {

    private static final Logger log = LoggerFactory.getLogger(PlatformAdminController.class);

    private final UpdatePriceCriteriaUseCase updatePriceCriteriaUseCase;
    private final GetPriceCriteriaHistoryQuery getPriceCriteriaHistoryQuery;

    public record UpdateCriteriaRequest(Instant effectiveAsOf, Map<String, PriceRangeBoundaryDto> definitions) {}
    public record PriceRangeBoundaryDto(BigDecimal min, BigDecimal max) {}

    public PlatformAdminController(UpdatePriceCriteriaUseCase updatePriceCriteriaUseCase,
                                   GetPriceCriteriaHistoryQuery getPriceCriteriaHistoryQuery) {
        this.updatePriceCriteriaUseCase = updatePriceCriteriaUseCase;
        this.getPriceCriteriaHistoryQuery = getPriceCriteriaHistoryQuery;
    }

    @PostMapping("/criteria")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<Void> updatePriceCriteria(@RequestBody UpdateCriteriaRequest request) {
        try {
            var definitions = request.definitions().entrySet().stream()
                    .collect(Collectors.toMap(
                            Map.Entry::getKey,
                            e -> new UpdatePriceCriteriaUseCase.Range(e.getValue().min(), e.getValue().max())
                    ));
            var command = new UpdatePriceCriteriaUseCase.Command(request.effectiveAsOf(), definitions);
            updatePriceCriteriaUseCase.updatePriceCriteria(command);
            return ResponseEntity.accepted().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            log.error("Failed to update price criteria", e);
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/criteria/history")
    @PreAuthorize("hasAuthority('admin')")
    public ResponseEntity<List<PriceRangeCriteriaUpdatedEvent>> getCriteriaHistory() {
        return ResponseEntity.ok(getPriceCriteriaHistoryQuery.getHistory());
    }
}
