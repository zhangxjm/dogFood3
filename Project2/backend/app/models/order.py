from sqlalchemy import Column, Integer, String, DateTime, ForeignKey, DECIMAL, Text, Enum
from sqlalchemy.sql import func
from sqlalchemy.orm import relationship
from ..database import Base
import enum

class OrderStatus(enum.Enum):
    PENDING = "pending"
    PAID = "paid"
    SHIPPED = "shipped"
    DELIVERED = "delivered"
    CANCELLED = "cancelled"

class Order(Base):
    __tablename__ = "orders"
    
    id = Column(Integer, primary_key=True, index=True, autoincrement=True)
    order_no = Column(String(50), unique=True, nullable=False)
    user_id = Column(Integer, ForeignKey("users.id"), nullable=False)
    address_id = Column(Integer, ForeignKey("addresses.id"), nullable=True)
    total_amount = Column(DECIMAL(10, 2), nullable=False)
    status = Column(String(20), default=OrderStatus.PENDING.value)
    remark = Column(Text, nullable=True)
    receiver_name = Column(String(50), nullable=False)
    receiver_phone = Column(String(20), nullable=False)
    receiver_address = Column(String(255), nullable=False)
    created_at = Column(DateTime, server_default=func.now())
    updated_at = Column(DateTime, server_default=func.now(), onupdate=func.now())
    
    user = relationship("User", backref="orders")
    items = relationship("OrderItem", backref="order", cascade="all, delete-orphan")
    
    def __repr__(self):
        return f"<Order {self.order_no}>"

class OrderItem(Base):
    __tablename__ = "order_items"
    
    id = Column(Integer, primary_key=True, index=True, autoincrement=True)
    order_id = Column(Integer, ForeignKey("orders.id"), nullable=False)
    product_id = Column(Integer, ForeignKey("products.id"), nullable=False)
    product_name = Column(String(100), nullable=False)
    product_image = Column(String(255), nullable=True)
    price = Column(DECIMAL(10, 2), nullable=False)
    quantity = Column(Integer, default=1)
    total_price = Column(DECIMAL(10, 2), nullable=False)
    unit = Column(String(20), default="份")
    created_at = Column(DateTime, server_default=func.now())
    
    product = relationship("Product", backref="order_items")
    
    def __repr__(self):
        return f"<OrderItem order_id={self.order_id}, product_id={self.product_id}>"
