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
import lk.techmart.dto.CreateProductRequest;
import lk.techmart.dto.ProductDto;
import lk.techmart.dto.RestockRequest;
import lk.techmart.ejb.InventoryService;
import lk.techmart.ejb.ProductService;

import java.util.List;

@Path("/products")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ProductResource {
    @EJB
    private ProductService productService;

    @EJB
    private InventoryService inventoryService;

    @GET
    public List<ProductDto> findAll() {
        return productService.findActiveProducts().stream()
                .map(ProductDto::from)
                .toList();
    }

    @GET
    @Path("/{id}")
    public ProductDto findOne(@PathParam("id") Long id) {
        return ProductDto.from(productService.findRequired(id));
    }

    @GET
    @Path("/low-stock")
    public List<ProductDto> findLowStock() {
        return inventoryService.findLowStockProducts().stream()
                .map(ProductDto::from)
                .toList();
    }

    @POST
    public Response create(CreateProductRequest request) {
        ProductDto product = ProductDto.from(productService.create(request));
        return Response.status(Response.Status.CREATED).entity(product).build();
    }

    @POST
    @Path("/{id}/restock")
    public ProductDto restock(@PathParam("id") Long id, RestockRequest request) {
        int quantity = request == null ? 0 : request.quantity;
        return ProductDto.from(productService.restock(id, quantity));
    }
}
