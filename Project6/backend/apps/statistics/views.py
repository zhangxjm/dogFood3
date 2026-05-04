from rest_framework import permissions
from rest_framework.response import Response
from rest_framework.views import APIView
from django.db.models import Count, Avg, Sum, Q
from django.utils import timezone
from datetime import timedelta
from apps.errors.models import ErrorBook, ErrorReview, Subject, KnowledgePoint, Tag


class DashboardStatsAPIView(APIView):
    permission_classes = [permissions.IsAuthenticated]

    def get(self, request):
        user = request.user
        now = timezone.now()
        
        total_errors = ErrorBook.objects.filter(user=user).count()
        
        today = now.date()
        today_errors = ErrorBook.objects.filter(
            user=user,
            created_at__date=today
        ).count()
        
        need_review = ErrorBook.objects.filter(
            Q(next_review_at__lte=now) | Q(next_review_at__isnull=True),
            user=user
        ).count()
        
        favorite_count = ErrorBook.objects.filter(user=user, is_favorite=True).count()
        
        subject_stats = ErrorBook.objects.filter(user=user).values(
            'subject__id', 'subject__name', 'subject__color'
        ).annotate(
            count=Count('id')
        ).order_by('-count')
        
        mastery_distribution = ErrorBook.objects.filter(user=user).values(
            'master_level'
        ).annotate(
            count=Count('id')
        ).order_by('master_level')
        
        difficulty_distribution = ErrorBook.objects.filter(user=user).values(
            'difficulty'
        ).annotate(
            count=Count('id')
        )
        
        return Response({
            'code': 200,
            'message': '获取成功',
            'data': {
                'total_errors': total_errors,
                'today_errors': today_errors,
                'need_review': need_review,
                'favorite_count': favorite_count,
                'subject_stats': list(subject_stats),
                'mastery_distribution': list(mastery_distribution),
                'difficulty_distribution': list(difficulty_distribution),
            }
        })


class StudyTrendAPIView(APIView):
    permission_classes = [permissions.IsAuthenticated]

    def get(self, request):
        user = request.user
        days = int(request.query_params.get('days', 7))
        end_date = timezone.now().date()
        start_date = end_date - timedelta(days=days - 1)
        
        date_list = []
        current = start_date
        while current <= end_date:
            date_list.append(current)
            current += timedelta(days=1)
        
        error_by_date = {}
        errors = ErrorBook.objects.filter(
            user=user,
            created_at__date__gte=start_date,
            created_at__date__lte=end_date
        ).extra(
            select={'date': 'date(created_at)'}
        ).values('date').annotate(count=Count('id'))
        
        for item in errors:
            error_by_date[item['date']] = item['count']
        
        review_by_date = {}
        reviews = ErrorReview.objects.filter(
            user=user,
            created_at__date__gte=start_date,
            created_at__date__lte=end_date
        ).extra(
            select={'date': 'date(created_at)'}
        ).values('date', 'result').annotate(count=Count('id'))
        
        for item in reviews:
            date_str = str(item['date'])
            if date_str not in review_by_date:
                review_by_date[date_str] = {'correct': 0, 'wrong': 0}
            review_by_date[date_str][item['result']] = item['count']
        
        trend_data = []
        for d in date_list:
            date_str = str(d)
            trend_data.append({
                'date': date_str,
                'error_count': error_by_date.get(d, 0),
                'review_correct': review_by_date.get(date_str, {}).get('correct', 0),
                'review_wrong': review_by_date.get(date_str, {}).get('wrong', 0),
            })
        
        return Response({
            'code': 200,
            'message': '获取成功',
            'data': {
                'trend': trend_data,
                'days': days
            }
        })


class WeakKnowledgePointsAPIView(APIView):
    permission_classes = [permissions.IsAuthenticated]

    def get(self, request):
        user = request.user
        limit = int(request.query_params.get('limit', 10))
        
        weak_kps = KnowledgePoint.objects.filter(
            error_books__user=user
        ).annotate(
            error_count=Count('error_books'),
            avg_mastery=Avg('error_books__master_level'),
            wrong_count=Sum('error_books__wrong_count')
        ).filter(
            error_count__gte=1
        ).order_by(
            'avg_mastery', '-error_count'
        )[:limit]
        
        result = []
        for kp in weak_kps:
            result.append({
                'id': kp.id,
                'name': kp.name,
                'subject_id': kp.subject_id,
                'subject_name': kp.subject.name if kp.subject else None,
                'error_count': kp.error_count,
                'avg_mastery': kp.avg_mastery or 0,
                'wrong_count': kp.wrong_count or 0,
            })
        
        return Response({
            'code': 200,
            'message': '获取成功',
            'data': result
        })


class SubjectDetailStatsAPIView(APIView):
    permission_classes = [permissions.IsAuthenticated]

    def get(self, request, subject_id):
        user = request.user
        
        errors = ErrorBook.objects.filter(user=user, subject_id=subject_id)
        
        total_count = errors.count()
        
        mastery_levels = errors.values('master_level').annotate(
            count=Count('id')
        ).order_by('master_level')
        
        difficulties = errors.values('difficulty').annotate(
            count=Count('id')
        )
        
        sources = errors.values('source').annotate(
            count=Count('id')
        )
        
        knowledge_points = KnowledgePoint.objects.filter(
            error_books__in=errors
        ).annotate(
            error_count=Count('error_books'),
            avg_mastery=Avg('error_books__master_level')
        ).order_by('-error_count')[:10]
        
        recent_reviews = ErrorReview.objects.filter(
            user=user,
            error_book__subject_id=subject_id
        ).select_related('error_book').order_by('-created_at')[:10]
        
        return Response({
            'code': 200,
            'message': '获取成功',
            'data': {
                'total_count': total_count,
                'mastery_levels': list(mastery_levels),
                'difficulties': list(difficulties),
                'sources': list(sources),
                'knowledge_points': [{
                    'id': kp.id,
                    'name': kp.name,
                    'error_count': kp.error_count,
                    'avg_mastery': kp.avg_mastery or 0
                } for kp in knowledge_points],
                'recent_reviews': [{
                    'id': r.id,
                    'error_book_title': r.error_book.title,
                    'result': r.result,
                    'created_at': r.created_at
                } for r in recent_reviews]
            }
        })


class TagStatsAPIView(APIView):
    permission_classes = [permissions.IsAuthenticated]

    def get(self, request):
        user = request.user
        
        tags = Tag.objects.filter(
            Q(user=user) | Q(is_system=True),
            error_books__user=user
        ).annotate(
            error_count=Count('error_books')
        ).order_by('-error_count')
        
        result = []
        for tag in tags:
            result.append({
                'id': tag.id,
                'name': tag.name,
                'color': tag.color,
                'is_system': tag.is_system,
                'error_count': tag.error_count,
            })
        
        return Response({
            'code': 200,
            'message': '获取成功',
            'data': result
        })


class ReviewPerformanceAPIView(APIView):
    permission_classes = [permissions.IsAuthenticated]

    def get(self, request):
        user = request.user
        days = int(request.query_params.get('days', 30))
        end_date = timezone.now()
        start_date = end_date - timedelta(days=days)
        
        total_reviews = ErrorReview.objects.filter(
            user=user,
            created_at__gte=start_date
        ).count()
        
        correct_reviews = ErrorReview.objects.filter(
            user=user,
            created_at__gte=start_date,
            result='correct'
        ).count()
        
        accuracy = 0
        if total_reviews > 0:
            accuracy = round(correct_reviews / total_reviews * 100, 2)
        
        daily_stats = ErrorReview.objects.filter(
            user=user,
            created_at__gte=start_date
        ).extra(
            select={'date': 'date(created_at)'}
        ).values('date', 'result').annotate(
            count=Count('id')
        ).order_by('date')
        
        return Response({
            'code': 200,
            'message': '获取成功',
            'data': {
                'total_reviews': total_reviews,
                'correct_reviews': correct_reviews,
                'accuracy': accuracy,
                'days': days,
                'daily_stats': list(daily_stats)
            }
        })
