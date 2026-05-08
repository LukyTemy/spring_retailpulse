package cz.mendelu.ea.domain.shippingdetail;

import cz.mendelu.ea.domain.order.OrderRepository;
import cz.mendelu.ea.utils.exceptions.NotFoundException;
import cz.mendelu.ea.utils.response.ArrayResponse;
import cz.mendelu.ea.utils.response.ObjectResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("shipping-details")
@Validated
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
  public ArrayResponse<ShippingDetailResponse> getShippingDetails() {
    return ArrayResponse.of(
        shippingDetailService.getAllShippingDetails(), shippingDetailMapper::toResponse);
  }

  @GetMapping(value = "/{id}", produces = "application/json")
  public ObjectResponse<ShippingDetailResponse> getShippingDetail(@PathVariable Long id) {
    ShippingDetail shippingDetail =
        shippingDetailService.getShippingDetail(id).orElseThrow(NotFoundException::new);
    return ObjectResponse.of(shippingDetail, shippingDetailMapper::toResponse);
  }

  @GetMapping(value = "/order/{orderId}", produces = "application/json")
  public ObjectResponse<ShippingDetailResponse> getShippingDetailByOrderId(@PathVariable String orderId) {
    ShippingDetail shippingDetail =
        shippingDetailService.getShippingDetailByOrderId(orderId).orElseThrow(NotFoundException::new);
    return ObjectResponse.of(shippingDetail, shippingDetailMapper::toResponse);
  }

  @PostMapping(value = "", produces = "application/json")
  @ResponseStatus(HttpStatus.CREATED)
  public ObjectResponse<ShippingDetailResponse> createShippingDetail(
      @RequestBody @Valid ShippingDetailRequest request) {
    ShippingDetail shippingDetail = shippingDetailMapper.toEntity(request, orderRepository);
    shippingDetailService.createShippingDetail(shippingDetail);
    return ObjectResponse.of(shippingDetail, shippingDetailMapper::toResponse);
  }

  @PutMapping(value = "/{id}", produces = "application/json")
  @ResponseStatus(HttpStatus.ACCEPTED)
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
  public void deleteShippingDetail(@PathVariable Long id) {
    shippingDetailService.deleteShippingDetail(id);
  }
}
