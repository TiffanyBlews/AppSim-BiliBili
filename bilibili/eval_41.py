import subprocess
import os


def validate_task_41(result=None, device_id=None, backup_dir=None):
    """
    测试任务41: 只验证导航栏关注动态页面里，是否完成了给逍遥散人的动态点赞相关操作。
    不加入 init，仅用于手动测试 eval_39 中的动态点赞是否能通过。
    """
    try:
        cmd_logcat = ['adb']
        if device_id:
            cmd_logcat.extend(['-s', device_id])
        cmd_logcat.extend(['logcat', '-d', '-s', 'BilibiliAutoTest:D'])

        log_result = subprocess.run(
            cmd_logcat,
            capture_output=True,
            text=True,
            timeout=10,
            encoding='utf-8',
            errors='ignore'
        )
        log_content = log_result.stdout

        if backup_dir:
            logcat_file_path = os.path.join(backup_dir, 'logcat_41.txt')
            with open(logcat_file_path, 'w', encoding='utf-8') as f:
                f.write(log_content)

        follow_page_entered = 'FOLLOW_PAGE_ENTERED' in log_content
        dynamic_list_loaded = 'DYNAMIC_LIST_LOADED' in log_content
        xiaoyao_liked = 'DYNAMIC_LIKE_CLICKED: up_xiaoyao' in log_content

        return follow_page_entered and dynamic_list_loaded and xiaoyao_liked

    except Exception:
        return False


if __name__ == '__main__':
    result = validate_task_41()
    print(result)
