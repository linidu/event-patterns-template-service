package com.eventpatternstemplate.mapper;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import com.eventpatternstemplate.mapper.EventPatternTemplateRecordMapper;
import com.eventpatternstemplate.model.EventPatternTemplateResponse;
import java.time.Instant;
import org.jooq.Record;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class EventPatternTemplateRecordMapperTest {

  @Test
  void map_doesNotFail_whenJsonColumnsAbsent() {
    Record rec = Mockito.mock(Record.class);

    when(rec.get("id", Long.class)).thenReturn(1L);
    when(rec.get("title", String.class)).thenReturn("T");
    when(rec.get("rationale", String.class)).thenReturn("R");
    when(rec.get("threshold", Integer.class)).thenReturn(2);
    when(rec.get("duration", Integer.class)).thenReturn(10);
    when(rec.get("published", Boolean.class)).thenReturn(Boolean.TRUE);
    when(rec.get("created_time", Instant.class)).thenReturn(Instant.EPOCH);
    when(rec.get("last_updated_time", Instant.class)).thenReturn(Instant.EPOCH);
    when(rec.get("group_by", String.class)).thenReturn("loc");
    when(rec.get("email_template_id", Long.class)).thenReturn(9L);

    EventPatternTemplateRecordMapper mapper = EventPatternTemplateRecordMapper.getInstance();

    EventPatternTemplateResponse dto = assertDoesNotThrow(() -> mapper.map(rec));

    assertEquals(1L, dto.getId());
    assertEquals("T", dto.getTitle());
    assertEquals("R", dto.getRationale());
    assertEquals(2, dto.getThreshold());
    assertEquals(10, dto.getDuration());
    assertEquals(Boolean.TRUE, dto.getPublished());
    assertEquals(Instant.EPOCH, dto.getCreatedTime());
    assertEquals(Instant.EPOCH, dto.getLastUpdatedTime());
    assertEquals("loc", dto.getGroupBy());
    assertEquals(9L, dto.getEmailTemplateId());
  }
}
