package lk.techmart.resource;

import jakarta.ejb.EJB;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lk.techmart.dto.CreateOrderRequest;
import lk.techmart.dto.OrderDto;
import lk.techmart.ejb.BusinessException;
import lk.techmart.ejb.OrderProcessingService;
import lk.techmart.ejb.OrderService;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Path("/orders")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class OrderResource {
    @EJB
    private OrderService orderService;

    @EJB
    private OrderProcessingService orderProcessingService;

    @POST
    public Response placeOrder(CreateOrderRequest request) {
        OrderDto order = orderService.placeOrder(request);
        return Response.status(Response.Status.ACCEPTED)
                .entity(order)
                .build();
    }

    @GET
    public List<OrderDto> recentOrders() {
        return orderService.findRecentOrders();
    }

    @GET
    @Path("/{id}")
    public OrderDto findOrder(@PathParam("id") Long id) {
        return orderService.findOrder(id);
    }

    @POST
    @Path("/{id}/process-now")
    public Response processNow(@PathParam("id") Long id) {
        Future<OrderDto> future = orderProcessingService.processOrderAsync(id);
        try {
            return Response.ok(future.get(2, TimeUnit.SECONDS)).build();
        } catch (TimeoutException exception) {
            return Response.accepted(Map.of(
                    "orderId", id,
                    "status", "PROCESSING",
                    "message", "Processing is still running; poll GET /api/orders/" + id
            )).build();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw BusinessException.conflict("Manual processing was interrupted.");
        } catch (ExecutionException exception) {
            Throwable cause = exception.getCause();
            if (cause instanceof BusinessException businessException) {
                throw businessException;
            }
            throw BusinessException.conflict(cause == null ? "Order processing failed." : cause.getMessage());
        }
    }
}
