package com.example.cinema_app.data.remote

import com.example.cinema_app.domain.model.Movie
import com.example.cinema_app.domain.model.ScreeningFormat
import com.example.cinema_app.domain.model.Seat
import com.example.cinema_app.domain.model.SeatMap
import com.example.cinema_app.domain.model.SeatType
import com.example.cinema_app.domain.model.Showtime
import com.example.cinema_app.domain.model.User
import java.util.Calendar
import kotlin.math.absoluteValue

/**
 * Static mock catalogue standing in for the backend database.
 * Posters/backdrops use deterministic placeholder images so they load online and
 * fall back to a generated gradient offline.
 */
object MockCatalog {

    private fun poster(seed: String) = "https://picsum.photos/seed/$seed/400/600"
    private fun backdrop(seed: String) = "https://picsum.photos/seed/${seed}bd/900/506"

    val nowShowing: List<Movie> = listOf(
        Movie(
            id = "m1",
            title = "Звёздный предел",
            tagline = "За краем известного нас ждёт начало",
            posterUrl = poster("m1"),
            backdropUrl = backdrop("m1"),
            genres = listOf("Фантастика", "Приключения"),
            rating = 8.7,
            durationMinutes = 148,
            releaseYear = 2026,
            ageRating = "12+",
            synopsis = "Экипаж первой межзвёздной экспедиции пересекает горизонт событий и обнаруживает, что время по ту сторону течёт иначе. Чтобы вернуться домой, им придётся переписать законы физики — и собственные судьбы.",
            director = "Адель Воронцова",
            cast = listOf("Марк Лазарев", "Иви Соколова", "Тимур Каплан", "Лея Норд"),
            isNowShowing = true,
        ),
        Movie(
            id = "m2",
            title = "Неоновый город",
            tagline = "В городе, который никогда не спит, правду продают по ночам",
            posterUrl = poster("m2"),
            backdropUrl = backdrop("m2"),
            genres = listOf("Боевик", "Триллер"),
            rating = 7.9,
            durationMinutes = 122,
            releaseYear = 2026,
            ageRating = "16+",
            synopsis = "Бывший детектив возвращается в мегаполис будущего, чтобы найти пропавшую сестру. Каждая улица скрывает синдикат, а каждый неоновый отблеск — ложь.",
            director = "Кирилл Дёмин",
            cast = listOf("Артём Власов", "Нина Кей", "Роман Гилл", "Дана Ли"),
            isNowShowing = true,
        ),
        Movie(
            id = "m3",
            title = "Тихая гавань",
            tagline = "Иногда чтобы найти себя, нужно потеряться",
            posterUrl = poster("m3"),
            backdropUrl = backdrop("m3"),
            genres = listOf("Драма", "Мелодрама"),
            rating = 8.2,
            durationMinutes = 109,
            releaseYear = 2025,
            ageRating = "12+",
            synopsis = "Архитектор из большого города приезжает в приморский посёлок продать дом покойной бабушки, но встречает людей, которые заставляют её переосмыслить, что значит быть дома.",
            director = "Софья Берег",
            cast = listOf("Аня Маркова", "Глеб Зорин", "Майя Орлова"),
            isNowShowing = true,
        ),
        Movie(
            id = "m4",
            title = "Хранители времени",
            tagline = "Каждая секунда стоит целой жизни",
            posterUrl = poster("m4"),
            backdropUrl = backdrop("m4"),
            genres = listOf("Фэнтези", "Приключения"),
            rating = 7.5,
            durationMinutes = 134,
            releaseYear = 2026,
            ageRating = "6+",
            synopsis = "Юная часовщица узнаёт, что её семья столетиями оберегает механизм, удерживающий ход времени. Когда механизм ломается, ей предстоит путешествие сквозь эпохи.",
            director = "Лука Ферро",
            cast = listOf("Эмма Дей", "Сэм Хант", "Оливер Грей", "Зоя Винтер"),
            isNowShowing = true,
        ),
        Movie(
            id = "m5",
            title = "Глубина",
            tagline = "На дне океана тебя никто не услышит",
            posterUrl = poster("m5"),
            backdropUrl = backdrop("m5"),
            genres = listOf("Триллер", "Ужасы"),
            rating = 7.1,
            durationMinutes = 98,
            releaseYear = 2026,
            ageRating = "18+",
            synopsis = "Глубоководная исследовательская станция теряет связь с поверхностью. Команда обнаруживает, что они не одни — и что нечто древнее проснулось во тьме.",
            director = "Хелена Брандт",
            cast = listOf("Виктор Ан", "Кира Свет", "Пол Денвер"),
            isNowShowing = true,
        ),
        Movie(
            id = "m6",
            title = "Последний рубеж",
            tagline = "Когда отступать некуда, рождаются легенды",
            posterUrl = poster("m6"),
            backdropUrl = backdrop("m6"),
            genres = listOf("Боевик", "Драма"),
            rating = 8.0,
            durationMinutes = 141,
            releaseYear = 2025,
            ageRating = "16+",
            synopsis = "Небольшой отряд удерживает горный перевал против превосходящих сил. История о братстве, выборе и цене, которую платят за рассвет.",
            director = "Дмитрий Сокол",
            cast = listOf("Илья Корн", "Грета Вальс", "Назар Тин", "Юна Бек"),
            isNowShowing = true,
        ),
        Movie(
            id = "m7",
            title = "Сны наяву",
            tagline = "Открой глаза — и поверь",
            posterUrl = poster("m7"),
            backdropUrl = backdrop("m7"),
            genres = listOf("Анимация", "Семейный"),
            rating = 8.4,
            durationMinutes = 96,
            releaseYear = 2026,
            ageRating = "0+",
            synopsis = "Девочка и её рисованный друг отправляются спасать угасающую фабрику снов. Тёплая, светящаяся история о воображении, которое движет миром.",
            director = "Студия «Лучик»",
            cast = listOf("Голоса: Поля Зима", "Тимоша Рай", "Ольга Свеж"),
            isNowShowing = true,
        ),
        Movie(
            id = "m8",
            title = "Дикая тропа",
            tagline = "Дорога меняет каждого, кто решится пройти",
            posterUrl = poster("m8"),
            backdropUrl = backdrop("m8"),
            genres = listOf("Драма", "Приключения"),
            rating = 7.7,
            durationMinutes = 117,
            releaseYear = 2025,
            ageRating = "12+",
            synopsis = "После потери близкого человека женщина в одиночку проходит тысячу километров горной тропы, оставляя позади старую жизнь шаг за шагом.",
            director = "Марта Лунд",
            cast = listOf("Рина Дол", "Каспер Ной", "Лина Грей"),
            isNowShowing = true,
        ),
    )

    val comingSoon: List<Movie> = listOf(
        Movie(
            id = "c1",
            title = "Эхо пустоты",
            tagline = "Скоро тишина заговорит",
            posterUrl = poster("c1"),
            backdropUrl = backdrop("c1"),
            genres = listOf("Фантастика", "Ужасы"),
            rating = 0.0,
            durationMinutes = 128,
            releaseYear = 2026,
            ageRating = "18+",
            synopsis = "Сигнал из дальнего космоса, который не должен существовать. Премьера скоро.",
            director = "Нэйт Холл",
            cast = listOf("Ева Грин-Уэй", "Том Аск", "Майя Рейн"),
            isNowShowing = false,
        ),
        Movie(
            id = "c2",
            title = "Карнавал теней",
            tagline = "Добро пожаловать. Билет обратно не предусмотрен",
            posterUrl = poster("c2"),
            backdropUrl = backdrop("c2"),
            genres = listOf("Фэнтези", "Триллер"),
            rating = 0.0,
            durationMinutes = 119,
            releaseYear = 2026,
            ageRating = "16+",
            synopsis = "Бродячий цирк приходит в город раз в сто лет. В этот раз кто-то решил остаться.",
            director = "Сильва Морро",
            cast = listOf("Дэн Кроу", "Аиша Бэл", "Феликс Орн"),
            isNowShowing = false,
        ),
        Movie(
            id = "c3",
            title = "Восход",
            tagline = "Каждый рассвет — это второй шанс",
            posterUrl = poster("c3"),
            backdropUrl = backdrop("c3"),
            genres = listOf("Драма"),
            rating = 0.0,
            durationMinutes = 105,
            releaseYear = 2026,
            ageRating = "12+",
            synopsis = "Три поколения одной семьи за один долгий день, который изменит всё.",
            director = "Ирис Кан",
            cast = listOf("Маргарет По", "Лев Дар", "Соня Мей"),
            isNowShowing = false,
        ),
        Movie(
            id = "c4",
            title = "Гонка на выживание",
            tagline = "Финишная черта — это только начало",
            posterUrl = poster("c4"),
            backdropUrl = backdrop("c4"),
            genres = listOf("Боевик", "Спорт"),
            rating = 0.0,
            durationMinutes = 113,
            releaseYear = 2026,
            ageRating = "16+",
            synopsis = "Подпольный турнир уличных гонок, где ставка — не деньги, а свобода.",
            director = "Рэй Болт",
            cast = listOf("Джесс Кайт", "Омар Фел", "Тэя Сонг"),
            isNowShowing = false,
        ),
    )

    val allMovies: List<Movie> = nowShowing + comingSoon

    fun findMovie(id: String): Movie? = allMovies.firstOrNull { it.id == id }

    private val cinemas = listOf("CinePass Арбат", "CinePass Сити", "CinePass Парк")
    private val halls = listOf("Зал 1 · Dolby Atmos", "Зал 3 · Premium", "Зал 5", "VIP Lounge")
    private val dailyTimes = listOf(10 to 30, 13 to 15, 16 to 0, 18 to 45, 21 to 30, 23 to 50)

    /** Deterministic set of screenings for a movie across the next 5 days. */
    fun showtimesFor(movieId: String): List<Showtime> {
        val movie = findMovie(movieId) ?: return emptyList()
        if (!movie.isNowShowing) return emptyList()
        val seed = movieId.hashCode().absoluteValue
        val result = mutableListOf<Showtime>()
        for (dayOffset in 0..4) {
            dailyTimes.forEachIndexed { idx, (h, m) ->
                // Vary which times exist per day so the schedule looks organic.
                if ((seed + dayOffset * 7 + idx * 13) % 5 == 0) return@forEachIndexed
                val pick = seed + dayOffset * 31 + idx * 17
                val format = when (pick % 7) {
                    0 -> ScreeningFormat.IMAX
                    1, 2 -> ScreeningFormat.THREE_D
                    3 -> ScreeningFormat.FOUR_DX
                    else -> ScreeningFormat.TWO_D
                }
                val base = when (format) {
                    ScreeningFormat.IMAX -> 650
                    ScreeningFormat.FOUR_DX -> 750
                    ScreeningFormat.THREE_D -> 520
                    ScreeningFormat.TWO_D -> 380
                } + if (h >= 18) 120 else 0
                result += Showtime(
                    id = "$movieId-d$dayOffset-t$idx",
                    movieId = movieId,
                    cinemaName = cinemas[pick % cinemas.size],
                    hallName = halls[pick % halls.size],
                    format = format,
                    startEpochMillis = dayAt(dayOffset, h, m),
                    basePrice = base,
                )
            }
        }
        return result.sortedBy { it.startEpochMillis }
    }

    /** Deterministic seat map for a screening; [extraBooked] adds runtime-reserved seats. */
    fun seatMapFor(showtimeId: String, extraBooked: Set<String>): SeatMap {
        val rows = 8
        val columns = 12
        val seed = showtimeId.hashCode().absoluteValue
        val basePrice = basePriceOf(showtimeId)
        val seats = buildList {
            for (r in 0 until rows) {
                val rowLabel = ('A' + r).toString()
                for (c in 0 until columns) {
                    val id = "$rowLabel${c + 1}"
                    val type = if (r >= rows - 2) SeatType.VIP else SeatType.STANDARD
                    val occupiedByMock = ((seed + r * 23 + c * 41) % 9) == 0
                    add(
                        Seat(
                            id = id,
                            row = r,
                            column = c,
                            rowLabel = rowLabel,
                            number = c + 1,
                            type = type,
                            isOccupied = occupiedByMock || id in extraBooked,
                        )
                    )
                }
            }
        }
        return SeatMap(showtimeId, rows, columns, basePrice, seats)
    }

    private fun basePriceOf(showtimeId: String): Int {
        // Recover the base price from the screening that owns this id.
        val movieId = showtimeId.substringBefore("-d")
        return showtimesFor(movieId).firstOrNull { it.id == showtimeId }?.basePrice ?: 450
    }

    val currentUser = User(
        id = "u1",
        name = "Алекс Морозов",
        email = "alex.morozov@cinepass.app",
        avatarUrl = "https://i.pravatar.cc/300?img=12",
        loyaltyPoints = 2480,
        memberSince = 2022,
    )

    private fun dayAt(dayOffset: Int, hour: Int, minute: Int): Long =
        Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, dayOffset)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
}
