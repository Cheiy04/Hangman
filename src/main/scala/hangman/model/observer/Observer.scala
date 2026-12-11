package hangman.model.observer

trait Observer[T] {
  def update(value: T): Unit
}
