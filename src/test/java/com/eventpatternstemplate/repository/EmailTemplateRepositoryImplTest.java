package com.eventpatternstemplate.repository;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.eventpatternstemplate.email.model.EmailTemplateRecord;
import com.eventpatternstemplate.repository.impl.EmailTemplateRepositoryImpl;
import java.util.Optional;
import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.Record;
import org.jooq.Record8;
import org.jooq.RecordMapper;
import org.jooq.SelectConditionStep;
import org.jooq.SelectField;
import org.jooq.SelectJoinStep;
import org.jooq.SelectOnConditionStep;
import org.jooq.SelectOnStep;
import org.jooq.SelectSelectStep;
import org.jooq.TableLike;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EmailTemplateRepositoryImplTest {

  @Mock private DSLContext dslContext;

  private EmailTemplateRepositoryImpl repository;

  @BeforeEach
  void setUp() {
    repository = new EmailTemplateRepositoryImpl(dslContext);
  }

  @Test
  void testGetEmailTemplateById() {
    EmailTemplateRecord emailTemplateRecord = new EmailTemplateRecord();
    emailTemplateRecord.setId(1);
    emailTemplateRecord.setTemplateName("Test Template");
    emailTemplateRecord.setCustomerName("Test Customer");
    emailTemplateRecord.setSubject("Subject");
    emailTemplateRecord.setBody("Body");
    emailTemplateRecord.setType("Type");

    Optional<EmailTemplateRecord> ofResult = Optional.of(emailTemplateRecord);

    SelectConditionStep<Record8<Object, Object, Object, Object, Object, Object, Object, Object>>
        selectConditionStep = mock(SelectConditionStep.class);
    when(selectConditionStep.fetchOptional(
            Mockito
                .<RecordMapper<
                        Record8<Object, Object, Object, Object, Object, Object, Object, Object>,
                        EmailTemplateRecord>>
                    any()))
        .thenReturn(ofResult);

    SelectOnConditionStep<Record8<Object, Object, Object, Object, Object, Object, Object, Object>>
        selectOnConditionStep = mock(SelectOnConditionStep.class);
    when(selectOnConditionStep.where(Mockito.<Condition>any())).thenReturn(selectConditionStep);

    SelectOnStep<Record8<Object, Object, Object, Object, Object, Object, Object, Object>>
        selectOnStep = mock(SelectOnStep.class);
    when(selectOnStep.on(Mockito.<Condition>any())).thenReturn(selectOnConditionStep);

    SelectJoinStep<Record8<Object, Object, Object, Object, Object, Object, Object, Object>>
        selectJoinStep = mock(SelectJoinStep.class);
    when(selectJoinStep.join(Mockito.<TableLike<Record>>any())).thenReturn(selectOnStep);

    SelectSelectStep<Record8<Object, Object, Object, Object, Object, Object, Object, Object>>
        selectSelectStep = mock(SelectSelectStep.class);
    when(selectSelectStep.from(Mockito.<TableLike<Record>>any())).thenReturn(selectJoinStep);

    when(dslContext.select(
            Mockito.<SelectField<Object>>any(),
            Mockito.<SelectField<Object>>any(),
            Mockito.<SelectField<Object>>any(),
            Mockito.<SelectField<Object>>any(),
            Mockito.<SelectField<Object>>any(),
            Mockito.<SelectField<Object>>any(),
            Mockito.<SelectField<Object>>any(),
            Mockito.<SelectField<Object>>any()))
        .thenReturn(selectSelectStep);

    Optional<EmailTemplateRecord> actualResult = repository.getEmailTemplateById("test-realm", 1L);

    verify(dslContext)
        .select(
            Mockito.<SelectField<Object>>any(),
            Mockito.<SelectField<Object>>any(),
            Mockito.<SelectField<Object>>any(),
            Mockito.<SelectField<Object>>any(),
            Mockito.<SelectField<Object>>any(),
            Mockito.<SelectField<Object>>any(),
            Mockito.<SelectField<Object>>any(),
            Mockito.<SelectField<Object>>any());

    verify(selectSelectStep).from(Mockito.<TableLike<Record>>any());
    verify(selectJoinStep).join(Mockito.<TableLike<Record>>any());
    verify(selectOnStep).on(Mockito.<Condition>any());
    verify(selectOnConditionStep).where(Mockito.<Condition>any());

    assertTrue(actualResult.isPresent());
    assertSame(emailTemplateRecord, actualResult.get());
  }
}
