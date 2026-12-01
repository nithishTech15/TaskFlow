package com.taskflow.di

import com.taskflow.data.repository.DefaultTaskRepository
import com.taskflow.data.repository.DefaultUserRepository
import com.taskflow.data.repository.TaskRepository
import com.taskflow.data.repository.UserRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindTaskRepository(impl: DefaultTaskRepository): TaskRepository

    @Binds
    abstract fun bindUserRepository(impl: DefaultUserRepository): UserRepository
}
