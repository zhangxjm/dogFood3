from app import create_app, db
from app.models import User, Category, Transaction, Budget

app = create_app()

@app.shell_context_processor
def make_shell_context():
    return {
        'db': db,
        'User': User,
        'Category': Category,
        'Transaction': Transaction,
        'Budget': Budget
    }

@app.cli.command()
def init_db():
    db.create_all()
    print('数据库初始化完成')

if __name__ == '__main__':
    with app.app_context():
        db.create_all()
    app.run(debug=True, host='0.0.0.0', port=5000)
