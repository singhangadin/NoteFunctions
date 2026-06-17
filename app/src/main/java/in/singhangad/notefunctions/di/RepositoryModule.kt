package `in`.singhangad.notefunctions.di

import `in`.singhangad.notefunctions.data.repository.NoteRepositoryImpl
import `in`.singhangad.notefunctions.domain.repository.NoteRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

  @Binds
  @Singleton
  abstract fun bindNoteRepository(impl: NoteRepositoryImpl): NoteRepository
}
