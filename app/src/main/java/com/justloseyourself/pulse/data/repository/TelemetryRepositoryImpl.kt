package com.justloseyourself.pulse.data.repository

import com.justloseyourself.pulse.data.mapper.toDomain
import com.justloseyourself.pulse.domain.model.TelemetrySnapshot
import com.justloseyourself.pulse.domain.repository.TelemetryRepository
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import java.io.IOException
import javax.inject.Inject

internal class ParseException(cause: Throwable) : Exception(cause)

class TelemetryRepositoryImpl @Inject constructor(
    private val dataSource: TelemetryDataSource,
) : TelemetryRepository {

    override suspend fun getSnapshot(): Result<TelemetrySnapshot> {
        return try {
            Result.success(dataSource.fetch().toDomain())
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (parse: SerializationException) {
            Result.failure(ParseException(parse))
        } catch (io: IOException) {
            Result.failure(io)
        } catch (other: Throwable) {
            Result.failure(other)
        }
    }
}
