package tn.esprit.autoloc.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.mapper.ContratMapper;
import tn.esprit.autoloc.mapper.PaiementMapper;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.service.ContratServiceImpl;
import tn.esprit.autoloc.service.IContratService;

@ExtendWith(OutputCaptureExtension.class)
class AspectsTest {

    private final IContratRepository repository = mock(IContratRepository.class);

    private IContratService proxy(Object... aspects) {
        AspectJProxyFactory factory = new AspectJProxyFactory(new ContratServiceImpl(repository,
                mock(ContratMapper.class), mock(IReservationRepository.class), mock(PaiementMapper.class)));
        for (Object aspect : aspects) {
            factory.addAspect(aspect);
        }
        return factory.getProxy();
    }

    @Test
    void beforeAroundAfterEntourentUnAppelDeService(CapturedOutput sortie) {
        when(repository.findAll()).thenReturn(java.util.List.of());

        assertEquals(0, proxy(new LoggingAspect(), new PerformanceAspect()).findAll().size());

        org.assertj.core.api.Assertions.assertThat(sortie.getOut())
                .contains("[@Before] IContratService.findAll()")
                .contains("[@After] IContratService.findAll()")
                .contains("[@Around] IContratService.findAll() exécutée en");
    }

    @Test
    void afterThrowingTraceEtLaisseRemonterLException(CapturedOutput sortie) {
        when(repository.findById(9L)).thenReturn(Optional.empty());
        IContratService service = proxy(new ExceptionHandlingAspect());

        assertThrows(ResourceNotFoundException.class, () -> service.findById(9L));

        org.assertj.core.api.Assertions.assertThat(sortie.getOut())
                .contains("[@AfterThrowing] IContratService.findById(..) a levé ResourceNotFoundException");
    }

    @Test
    void afterReturningNeSeDeclencheQueSurUneLectureReussie(CapturedOutput sortie) {
        when(repository.findAll()).thenReturn(java.util.List.of());
        when(repository.findById(9L)).thenReturn(Optional.empty());
        IContratService service = proxy(new ResultLoggingAspect());

        service.findAll();
        assertThrows(ResourceNotFoundException.class, () -> service.findById(9L));

        org.assertj.core.api.Assertions.assertThat(sortie.getOut())
                .contains("[@AfterReturning] IContratService.findAll() a retourné 0 élément(s)")
                .doesNotContain("[@AfterReturning] IContratService.findById");
    }
}
