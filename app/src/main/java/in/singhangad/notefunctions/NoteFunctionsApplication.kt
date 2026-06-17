package `in`.singhangad.notefunctions

import android.app.Application
import androidx.appfunctions.service.AppFunctionConfiguration
import `in`.singhangad.notefunctions.appfunctions.NoteFunctions
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/**
 * `@HiltAndroidApp` triggers Hilt's code generation and creates the application
 * component. Because [NoteFunctions] has constructor dependencies, the AppFunctions
 * runtime can't build it on its own — so we hand it the Hilt-provided instance via
 * an [AppFunctionConfiguration.Provider] factory.
 */
@HiltAndroidApp
class NoteFunctionsApplication : Application(), AppFunctionConfiguration.Provider {

  @Inject lateinit var noteFunctions: NoteFunctions

  override val appFunctionConfiguration: AppFunctionConfiguration
    get() = AppFunctionConfiguration.Builder()
      .addEnclosingClassFactory(NoteFunctions::class.java) { noteFunctions }
      .build()
}
