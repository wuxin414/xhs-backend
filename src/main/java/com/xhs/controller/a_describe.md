
| Controller | 映射路径 | 接口数 | 对应Service |
|-----------|---------|--------|-------------|
| `UserController` | /user | 7 | UserService |
| `NoteController` | /note | 11 | NoteService |
| `CommentController` | /comment | 3 | CommentService |
| `LikeController` | /like | 3 | LikeService |
| `FavoriteController` | /favorite | 4 | FavoriteService |
| `FollowController` | /follow | 5 | FollowService |
| `MessageController` | /message | 4 | MessageService |
| `NotificationController` | /notification | 4 | NotificationService |
| `SettingsController` | /settings | 7 | SettingsService |
| `CollectionController` | /collection | 5 | CollectionService |
| `HistoryController` | /history | 3 | HistoryService |
| `FileController` | /file | 1 | FileService |

**Controller 设计模式**: 所有 Controller 都遵循同样的模式：
```java
@RestController
@RequestMapping("/xxx")
@RequiredArgsConstructor
public class XxxController {
    private final XxxService xxxService;
    
    @GetMapping("/list")
    public Result<PageResult<XxxDTO>> list(...) {
        return Result.success(xxxService.list(...));
    }
    
    @PostMapping("/action")
    public Result<XxxDTO> action(...) {
        return Result.success(xxxService.action(...));
    }
}
```
- Controller 只负责参数接收和结果包装，业务逻辑全部在 Service 层
- 使用 `@RequiredArgsConstructor`（Lombok）自动注入依赖
- 返回统一用 `Result<T>` 包装