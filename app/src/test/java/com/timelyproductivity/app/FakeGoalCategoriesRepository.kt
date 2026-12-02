package com.timelyproductivity.app

import com.timelyproductivity.app.data.goal.category.GoalCategoriesRepository
import com.timelyproductivity.app.data.goal.category.GoalCategory
import kotlinx.coroutines.flow.Flow

class FakeGoalCategoriesRepository : GoalCategoriesRepository {
    override suspend fun insertCategory(category: GoalCategory): Long {
        TODO("Not yet implemented")
    }

    override suspend fun updateCategory(category: GoalCategory) {
        TODO("Not yet implemented")
    }

    override suspend fun deleteCategory(category: GoalCategory) {
        TODO("Not yet implemented")
    }

    override fun getCategories(): Flow<List<GoalCategory>> {
        TODO("Not yet implemented")
    }

}