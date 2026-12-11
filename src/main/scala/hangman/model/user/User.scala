package hangman.model.user

case class User(name: String) {
  require(name.trim.nonEmpty, "User name cannot be empty.")
  val displayName: String = name.trim
}

trait UserRepository {
  def save(user: User): Unit
  def find(name: String): Option[User]
}

class InMemoryUserRepository extends UserRepository {
  private var users: Map[String, User] = Map.empty

  override def save(user: User): Unit =
    users = users.updated(user.displayName, user)

  override def find(name: String): Option[User] =
    users.get(name.trim)
}
