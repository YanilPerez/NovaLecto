package com.novalecto.data.local.mapper

import com.novalecto.data.local.db.Administrator as AdministratorEntity
import com.novalecto.data.local.db.Avatar as AvatarEntity
import com.novalecto.data.local.db.Book as BookEntity
import com.novalecto.data.local.db.BookChapter as BookChapterEntity
import com.novalecto.data.local.db.ChildProfile as ChildProfileEntity
import com.novalecto.data.local.db.ContentBlock as ContentBlockEntity
import com.novalecto.data.local.db.DictionaryEntry as DictionaryEntryEntity
import com.novalecto.data.local.db.ReadingProgress as ReadingProgressEntity
import com.novalecto.data.local.db.SavedWord as SavedWordEntity
import com.novalecto.domain.model.Administrator
import com.novalecto.domain.model.Avatar
import com.novalecto.domain.model.Book
import com.novalecto.domain.model.BookAgeGroup
import com.novalecto.domain.model.BookChapter
import com.novalecto.domain.model.BookDifficulty
import com.novalecto.domain.model.BookGenre
import com.novalecto.domain.model.BookLength
import com.novalecto.domain.model.ChildProfile
import com.novalecto.domain.model.ContentBlock
import com.novalecto.domain.model.ContentBlockType
import com.novalecto.domain.model.DictionaryEntry
import com.novalecto.domain.model.PublicationStatus
import com.novalecto.domain.model.ReadingProgress
import com.novalecto.domain.model.SavedWord

internal fun AdministratorEntity.toDomain(): Administrator = Administrator(
    id = id,
    pinHash = pinHash,
    pinSalt = pinSalt,
    hashAlgorithm = hashAlgorithm,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

internal fun AvatarEntity.toDomain(): Avatar = Avatar(
    id = id,
    code = code,
    displayName = displayName,
    assetKey = assetKey,
    sortOrder = sortOrder.toInt(),
)

internal fun ChildProfileEntity.toDomain(): ChildProfile = ChildProfile(
    id = id,
    administratorId = administratorId,
    nickname = nickname,
    age = age.toInt(),
    avatarId = avatarId,
    totalXp = totalXp.toInt(),
    preferredFontSizeSp = preferredFontSizeSp.toInt(),
    lastOpenedBookId = lastOpenedBookId,
    isActive = isActive != 0L,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

internal fun BookEntity.toDomain(): Book = Book(
    id = id,
    title = title,
    description = description,
    author = author,
    ageGroup = enumOrDefault(ageGroup, BookAgeGroup.AGE_8_9),
    genre = enumOrDefault(genre, BookGenre.ADVENTURE),
    difficulty = enumOrDefault(difficulty, BookDifficulty.EASY),
    lengthCategory = enumOrDefault(lengthCategory, BookLength.SHORT),
    coverPath = coverPath,
    publicationStatus = enumOrDefault(publicationStatus, PublicationStatus.DRAFT),
    isReviewed = isReviewed != 0L,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

internal fun BookChapterEntity.toDomain(): BookChapter = BookChapter(
    id = id,
    bookId = bookId,
    chapterNumber = chapterNumber.toInt(),
    title = title,
)

internal fun ContentBlockEntity.toDomain(): ContentBlock = ContentBlock(
    id = id,
    chapterId = chapterId,
    blockOrder = blockOrder.toInt(),
    blockType = enumOrDefault(blockType, ContentBlockType.TEXT),
    textContent = textContent,
    imagePath = imagePath,
    caption = caption,
)

internal fun ReadingProgressEntity.toDomain(): ReadingProgress = ReadingProgress(
    id = id,
    profileId = profileId,
    bookId = bookId,
    currentChapterId = currentChapterId,
    currentBlockId = currentBlockId,
    progressPercent = progressPercent,
    readingSeconds = readingSeconds,
    isCompleted = isCompleted != 0L,
    lastReadAt = lastReadAt,
    completedAt = completedAt,
)

internal fun DictionaryEntryEntity.toDomain(): DictionaryEntry = DictionaryEntry(
    id = id,
    word = word,
    normalizedWord = normalizedWord,
    partOfSpeech = partOfSpeech,
    definition = definition,
    exampleSentence = exampleSentence,
    createdAt = createdAt,
)

internal fun SavedWordEntity.toDomain(): SavedWord = SavedWord(
    profileId = profileId,
    normalizedWord = normalizedWord,
    displayWord = displayWord,
    partOfSpeech = partOfSpeech,
    definition = definition,
    exampleSentence = exampleSentence,
    bookId = bookId,
    savedAt = savedAt,
)

private inline fun <reified T : Enum<T>> enumOrDefault(raw: String, fallback: T): T =
    enumValues<T>().firstOrNull { it.name == raw } ?: fallback
