package com.example.playlistmaker.data.favorites

import com.example.playlistmaker.data.TrackMapper
import com.example.playlistmaker.domain.media.FavTrackRepository
import com.example.playlistmaker.data.db.dao.TrackDao
import com.example.playlistmaker.data.db.entity.TrackEntity
import com.example.playlistmaker.domain.models.Track
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavTrackRepositoryImpl(private val trackDao: TrackDao) : FavTrackRepository {
    override fun getFavTracks(): Flow<List<Track>> =
        trackDao.getFavTracks().map(::convertFromEntity)

    override suspend fun addToFavorites(track: Track) =
        trackDao.insertTrack(TrackMapper.toDao(track))

    override suspend fun deleteFavTrack(trackId: String) =
        trackDao.deleteTrack(trackId)

    override fun getFavTracksIds(): Flow<List<String>> =
        trackDao.getFavTracksIds()

    private fun convertFromEntity(tracks: List<TrackEntity>): List<Track> {
        return tracks.map { track -> TrackMapper.toDomain(track) }
    }
}