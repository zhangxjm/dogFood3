def register_blueprints(app):
    from .auth import auth_bp
    from .user import user_bp
    from .category import category_bp
    from .job import job_bp
    from .resume import resume_bp
    from .application import application_bp
    from .favorite import favorite_bp
    from .review import review_bp
    from .upload import upload_bp
    
    app.register_blueprint(auth_bp, url_prefix='/api/auth')
    app.register_blueprint(user_bp, url_prefix='/api/user')
    app.register_blueprint(category_bp, url_prefix='/api/categories')
    app.register_blueprint(job_bp, url_prefix='/api/jobs')
    app.register_blueprint(resume_bp, url_prefix='/api/resume')
    app.register_blueprint(application_bp, url_prefix='/api/applications')
    app.register_blueprint(favorite_bp, url_prefix='/api/favorites')
    app.register_blueprint(review_bp, url_prefix='/api/reviews')
    app.register_blueprint(upload_bp, url_prefix='/api/upload')
