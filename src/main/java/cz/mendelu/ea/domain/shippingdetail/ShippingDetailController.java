package cz.mendelu.ea.domain.shippingdetail;

import cz.mendelu.ea.domain.order.OrderRepository;
import cz.mendelu.ea.utils.exceptions.NotFoundException;
import cz.mendelu.ea.utils.response.ArrayResponse;
import cz.mendelu.ea.utils.response.ObjectResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("shipping-details")
@Validated
@Tag(name = "Shipping Details", description = "CRUD operations for shipping details")
@SecurityRequirement(name = "bearerAuth")
public class ShippingDetailController {

  private final ShippingDetailService shippingDetailService;
  private final ShippingDetailMapper shippingDetailMapper;
  private final OrderRepository orderRepository;

  public ShippingDetailController(
      ShippingDetailService shippingDetailService,
      ShippingDetailMapper shippingDetailMapper,
      OrderRepository orderRepository) {
    this.shippingDetailService = shippingDetailService;
    this.shippingDetailMapper = shippingDetailMapper;
    this.orderRepository = orderRepository;
  }

  @GetMapping(value = "", produces = "application/json")
  @Operation(summary = "List shipping details")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Shipping details listed",
        content =
            @Content(
                array =
                    @ArraySchema(schema = @Schema(implementation = ShippingDetailResponse.class))))
  })
  public ArrayResponse<ShippingDetailResponse> getShippingDetails(
      @RequestParam(defaultValue = "1") int page,
      @RequestParam(required = false) String search,
      @RequestParam(defaultValue = "shippingDetailId") String sort,
      @RequestParam(defaultValue = "asc") String direction) {
    int normalizedPage = shippingDetailService.normalizePage(page);
    return ArrayResponse.of(
        shippingDetailService.getShippingDetails(normalizedPage, search, sort, direction),
        shippingDetailMapper::toResponse,
        normalizedPage);
  }

  @GetMapping(value = "/{id}", produces = "application/json")
  @Operation(summary = "Get shipping detail by id")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Shipping detail found",
        content = @Content(schema = @Schema(implementation = ShippingDetailResponse.class))),
    @ApiResponse(
        responseCode = "404",
        description = "Shipping detail not found",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class)))
  })
  public ObjectResponse<ShippingDetailResponse> getShippingDetail(@PathVariable Long id) {
    ShippingDetail shippingDetail =
        shippingDetailService.getShippingDetail(id).orElseThrow(NotFoundException::new);
    return ObjectResponse.of(shippingDetail, shippingDetailMapper::toResponse);
  }

  @GetMapping(value = "/order/{orderId}", produces = "application/json")
  @Operation(summary = "Get shipping detail by order id")
  @ApiResponses({
    @ApiResponse(
        responseCode = "200",
        description = "Shipping detail found",
        content = @Content(schema = @Schema(implementation = ShippingDetailResponse.class))),
    @ApiResponse(
        responseCode = "404",
        description = "Shipping detail not found",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class)))
  })
  public ObjectResponse<ShippingDetailResponse> getShippingDetailByOrderId(
      @PathVariable String orderId) {
    ShippingDetail shippingDetail =
        shippingDetailService
            .getShippingDetailByOrderId(orderId)
            .orElseThrow(NotFoundException::new);
    return ObjectResponse.of(shippingDetail, shippingDetailMapper::toResponse);
  }

  @PostMapping(value = "", produces = "application/json")
  @ResponseStatus(HttpStatus.CREATED)
  @Operation(summary = "Create shipping detail")
  @ApiResponses({
    @ApiResponse(
        responseCode = "201",
        description = "Shipping detail created",
        content = @Content(schema = @Schema(implementation = ShippingDetailResponse.class))),
    @ApiResponse(
        responseCode = "400",
        description = "Validation error",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class))),
    @ApiResponse(
        responseCode = "404",
        description = "Referenced order not found",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class)))
  })
  @io.swagger.v3.oas.annotations.parameters.RequestBody(
      description = "Shipping detail create payload",
      required = true,
      content = @Content(schema = @Schema(implementation = ShippingDetailRequest.class)))
  public ObjectResponse<ShippingDetailResponse> createShippingDetail(
      @RequestBody @Valid ShippingDetailRequest request) {
    ShippingDetail shippingDetail = shippingDetailMapper.toEntity(request, orderRepository);
    shippingDetailService.createShippingDetail(shippingDetail);
    return ObjectResponse.of(shippingDetail, shippingDetailMapper::toResponse);
  }

  @PutMapping(value = "/{id}", produces = "application/json")
  @ResponseStatus(HttpStatus.ACCEPTED)
  @Operation(summary = "Update shipping detail")
  @ApiResponses({
    @ApiResponse(
        responseCode = "202",
        description = "Shipping detail updated",
        content = @Content(schema = @Schema(implementation = ShippingDetailResponse.class))),
    @ApiResponse(
        responseCode = "400",
        description = "Validation error",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class))),
    @ApiResponse(
        responseCode = "404",
        description = "Shipping detail or order not found",
        content =
            @Content(
                schema =
                    @Schema(implementation = cz.mendelu.ea.utils.response.ErrorResponse.class)))
  })
  @io.swagger.v3.oas.annotations.parameters.RequestBody(
      description = "Shipping detail update payload",
      required = true,
      content = @Content(schema = @Schema(implementation = ShippingDetailRequest.class)))
  public ObjectResponse<ShippingDetailResponse> updateShippingDetail(
      @PathVariable Long id, @RequestBody @Valid ShippingDetailRequest request) {
    ShippingDetail shippingDetail =
        shippingDetailService.getShippingDetail(id).orElseThrow(NotFoundException::new);
    shippingDetailMapper.updateEntityFromRequest(request, shippingDetail, orderRepository);
    shippingDetailService.updateShippingDetail(id, shippingDetail);
    return ObjectResponse.of(shippingDetail, shippingDetailMapper::toResponse);
  }

  @DeleteMapping(value = "/{id}", produces = "application/json")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  @Operation(summary = "Delete shipping detail")
  @ApiResponses({
    @ApiResponse(responseCode = "204", description = "Shipping detail deleted"),
    @ApiResponse(responseCode = "404", description = "Shipping detail not found")
  })
  public void deleteShippingDetail(@PathVariable Long id) {
    shippingDetailService.deleteShippingDetail(id);
  }
}
