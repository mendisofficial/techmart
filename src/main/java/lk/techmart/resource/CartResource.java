package lk.techmart.resource;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.SessionScoped;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lk.techmart.dto.CartItemDto;
import lk.techmart.ejb.ShoppingCartBean;

import java.io.Serializable;
import java.util.List;

@Path("/cart")
@SessionScoped
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class CartResource implements Serializable {
    @EJB
    private ShoppingCartBean shoppingCart;

    @GET
    public List<CartItemDto> getItems() {
        return shoppingCart.getItems();
    }

    @POST
    @Path("/items")
    public Response addItem(CartItemDto item) {
        shoppingCart.addItem(item.productId, item.quantity);
        return Response.status(Response.Status.CREATED)
                .entity(shoppingCart.getItems())
                .build();
    }

    @DELETE
    @Path("/items/{productId}")
    public List<CartItemDto> removeItem(@PathParam("productId") Long productId) {
        shoppingCart.removeItem(productId);
        return shoppingCart.getItems();
    }

    @DELETE
    public Response clear() {
        shoppingCart.clear();
        return Response.noContent().build();
    }
}
