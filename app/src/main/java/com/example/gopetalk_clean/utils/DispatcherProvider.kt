interface DispatcherProvider { val io: CoroutineDispatcher; val main: CoroutineDispatcher; val default: CoroutineDispatcher }
class DefaultDispatcherProvider: DispatcherProvider {
    override val io = Dispatchers.IO; override val main = Dispatchers.Main; override val default = Dispatchers.Default
}
