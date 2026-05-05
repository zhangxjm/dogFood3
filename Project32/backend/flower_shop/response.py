from rest_framework.renderers import JSONRenderer
from rest_framework.response import Response


class CustomJSONRenderer(JSONRenderer):
    def render(self, data, accepted_media_type=None, renderer_context=None):
        response = renderer_context.get('response') if renderer_context else None
        status_code = response.status_code if response else 200

        if status_code >= 200 and status_code < 300:
            custom_data = {
                'code': 200,
                'message': 'success',
                'data': data
            }
        else:
            custom_data = {
                'code': status_code,
                'message': data.get('detail', 'error') if isinstance(data, dict) else str(data),
                'data': None
            }

        return super().render(custom_data, accepted_media_type, renderer_context)


def success_response(data=None, message='success', code=200):
    return Response({
        'code': code,
        'message': message,
        'data': data
    }, status=code)


def error_response(message='error', code=400, data=None):
    return Response({
        'code': code,
        'message': message,
        'data': data
    }, status=code)
