from sqlalchemy import Column, Integer, String, DateTime, Boolean, Text, DECIMAL, ForeignKey
from sqlalchemy.sql import func
from sqlalchemy.orm import relationship
from ..database import Base

class Product(Base):
    __tablename__ = "products"
    
    id = Column(Integer, primary_key=True, index=True, autoincrement=True)
    name = Column(String(100), nullable=False)
    category_id = Column(Integer, ForeignKey("categories.id"), nullable=False)
    price = Column(DECIMAL(10, 2), nullable=False)
    original_price = Column(DECIMAL(10, 2), nullable=True)
    stock = Column(Integer, default=0)
    sales = Column(Integer, default=0)
    image = Column(String(255), nullable=True)
    images = Column(Text, nullable=True)
    description = Column(Text, nullable=True)
    detail = Column(Text, nullable=True)
    is_on_sale = Column(Boolean, default=True)
    is_hot = Column(Boolean, default=False)
    is_new = Column(Boolean, default=False)
    sort_order = Column(Integer, default=0)
    unit = Column(String(20), default="份")
    created_at = Column(DateTime, server_default=func.now())
    updated_at = Column(DateTime, server_default=func.now(), onupdate=func.now())
    
    category = relationship("Category", backref="products")
    
    def __repr__(self):
        return f"<Product {self.name}>"
