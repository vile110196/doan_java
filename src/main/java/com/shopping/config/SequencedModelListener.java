package com.shopping.config;

import com.shopping.model.SequencedModel;
import com.shopping.service.SequenceGeneratorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.mapping.event.AbstractMongoEventListener;
import org.springframework.data.mongodb.core.mapping.event.BeforeConvertEvent;
import org.springframework.stereotype.Component;

@Component
public class SequencedModelListener extends AbstractMongoEventListener<SequencedModel> {

    private final SequenceGeneratorService sequenceGenerator;

    @Autowired
    public SequencedModelListener(SequenceGeneratorService sequenceGenerator) {
        this.sequenceGenerator = sequenceGenerator;
    }

    @Override
    public void onBeforeConvert(BeforeConvertEvent<SequencedModel> event) {
        SequencedModel source = event.getSource();
        if (source.getId() <= 0) {
            source.setId(sequenceGenerator.generateSequence(source.getSequenceName()));
        }
    }
}
