import request from "@/utils/request";

export function getTicketTypeList(attractionId) {
  return request.get(`/ticket-type/list/${attractionId}`);
}

export function getTicketTypePage(params) {
  return request.get("/ticket-type/page", { params });
}

export function createTicketType(data) {
  return request.post("/ticket-type", data);
}

export function updateTicketType(data) {
  return request.put("/ticket-type", data);
}

export function deleteTicketType(id) {
  return request.delete(`/ticket-type/${id}`);
}
