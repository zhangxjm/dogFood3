from django.core.management.base import BaseCommand
from django.contrib.auth import get_user_model

User = get_user_model()


class Command(BaseCommand):
    help = 'Initialize admin user'

    def handle(self, *args, **options):
        admin_username = 'admin'
        admin_password = 'admin123456'
        admin_email = 'admin@example.com'

        if not User.objects.filter(username=admin_username).exists():
            admin = User.objects.create_superuser(
                username=admin_username,
                email=admin_email,
                password=admin_password,
                nickname='系统管理员',
                is_admin=True,
            )
            self.stdout.write(
                self.style.SUCCESS(
                    f'Admin user created successfully!\n'
                    f'Username: {admin_username}\n'
                    f'Password: {admin_password}'
                )
            )
        else:
            self.stdout.write(
                self.style.WARNING('Admin user already exists')
            )
