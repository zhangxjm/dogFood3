import request from "@/utils/request";

export function createOrder(data) {
  return request.post("/order/create", data);
}

export function payOrder(orderId) {
  return request.post(`/order/pay/${orderId}`);
}

export function getOrderDetail(orderId) {
  return request.get(`/order/detail/${orderId}`);
}

export function getMyOrders(params) {
  return request.get("/order/my-orders", { params });
}

export function applyRefund(orderId, data) {
  return request.post(`/order/refund/${orderId}`, data);
}

export function cancelOrder(orderId) {
  return request.post(`/order/cancel/${orderId}`);
}

export function getOrderPage(params) {
  return request.get("/order/page", { params });
}

export function verifyOrder(orderId) {
  return request.post(`/order/verify/${orderId}`);
}

export function getStatistics() {
  return request.get("/order/statistics");
}
