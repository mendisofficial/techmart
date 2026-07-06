package lk.techmart.resource;

import jakarta.ejb.EJB;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lk.techmart.dto.MetricDto;
import lk.techmart.ejb.PerformanceMonitorBean;

import java.util.List;
import java.util.Map;

@Path("/metrics")
@Produces(MediaType.APPLICATION_JSON)
public class MetricsResource {
    @EJB
    private PerformanceMonitorBean performanceMonitor;

    @GET
    public List<MetricDto> snapshot() {
        return performanceMonitor.snapshot();
    }

    @POST
    @Path("/reset")
    public Response reset() {
        performanceMonitor.reset();
        return Response.ok(Map.of("message", "Metrics reset.")).build();
    }
}
