from rest_framework.views import exception_handler
from rest_framework.response import Response
from rest_framework import status


def custom_exception_handler(exc, context):
    response = exception_handler(exc, context)

    if response is not None:
        custom_response = {
            'code': response.status_code,
            'message': get_error_message(response),
            'data': None,
        }
        response.data = custom_response
    else:
        custom_response = {
            'code': status.HTTP_500_INTERNAL_SERVER_ERROR,
            'message': str(exc),
            'data': None,
        }
        response = Response(custom_response, status=status.HTTP_500_INTERNAL_SERVER_ERROR)

    return response


def get_error_message(response):
    if isinstance(response.data, dict):
        if 'detail' in response.data:
            return response.data['detail']
        if 'non_field_errors' in response.data:
            return response.data['non_field_errors'][0]
        for key, value in response.data.items():
            if isinstance(value, list) and len(value) > 0:
                return f"{key}: {value[0]}"
            return f"{key}: {value}"
    elif isinstance(response.data, list) and len(response.data) > 0:
        return response.data[0]
    return '请求失败'
