from flask import Flask
from flask_sqlalchemy import SQLAlchemy
from flask_migrate import Migrate
from flask_login import LoginManager
from flask_cors import CORS
from app.config import Config

db = SQLAlchemy()
migrate = Migrate()
login_manager = LoginManager()

def create_app(config_class=Config):
    app = Flask(__name__)
    app.config.from_object(config_class)
    
    CORS(app, supports_credentials=True)
    
    db.init_app(app)
    migrate.init_app(app, db)
    login_manager.init_app(app)
    login_manager.login_view = 'auth.login'
    login_manager.session_protection = 'strong'
    
    from app.routes.auth import auth as auth_blueprint
    app.register_blueprint(auth_blueprint, url_prefix='/api/auth')
    
    from app.routes.transactions import transactions as transactions_blueprint
    app.register_blueprint(transactions_blueprint, url_prefix='/api/transactions')
    
    from app.routes.categories import categories as categories_blueprint
    app.register_blueprint(categories_blueprint, url_prefix='/api/categories')
    
    from app.routes.budgets import budgets as budgets_blueprint
    app.register_blueprint(budgets_blueprint, url_prefix='/api/budgets')
    
    from app.routes.reports import reports as reports_blueprint
    app.register_blueprint(reports_blueprint, url_prefix='/api/reports')
    
    @app.route('/api/health')
    def health():
        return {'status': 'ok', 'message': 'Accounting API is running'}
    
    return app

from app import models
